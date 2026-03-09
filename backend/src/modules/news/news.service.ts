import { Injectable, NotFoundException } from '@nestjs/common';
import { Prisma } from '@prisma/client';
import slugify from 'slugify';
import { NewsRepository } from './news.repository';
import { RedisService } from '../redis/redis.service';
import { CreateArticleDto } from './dto/create-article.dto';
import { UpdateArticleDto } from './dto/update-article.dto';
import { QueryArticlesDto } from './dto/query-articles.dto';

// TTL de cache en segundos
const CACHE_TTL = {
  LIST: 300,       // 5 min - listado general
  ARTICLE: 600,    // 10 min - articulo individual
  BREAKING: 60,    // 1 min - noticias de ultima hora
  FEATURED: 300,   // 5 min - destacadas
};

@Injectable()
export class NewsService {
  constructor(
    private readonly newsRepository: NewsRepository,
    private readonly redisService: RedisService,
  ) {}

  async findAll(query: QueryArticlesDto) {
    const { page = 1, limit = 20, category, search, featured, breaking } = query;

    // Clave de cache basada en los parametros del query
    const cacheKey = `news:list:${page}:${limit}:${category || ''}:${search || ''}:${featured || ''}:${breaking || ''}`;
    const ttl = breaking ? CACHE_TTL.BREAKING : featured ? CACHE_TTL.FEATURED : CACHE_TTL.LIST;

    return this.redisService.getOrSet(cacheKey, ttl, async () => {
      const where: Prisma.ArticleWhereInput = {};

      if (category) {
        where.category = { slug: category };
      }
      if (search) {
        where.OR = [
          { title: { contains: search, mode: 'insensitive' } },
          { summary: { contains: search, mode: 'insensitive' } },
        ];
      }
      if (featured) {
        where.isFeatured = true;
      }
      if (breaking) {
        where.isBreaking = true;
      }

      return this.newsRepository.findAll({ page, limit, where });
    });
  }

  async findBySlug(slug: string) {
    const cacheKey = `news:article:${slug}`;

    const article = await this.redisService.getOrSet(cacheKey, CACHE_TTL.ARTICLE, async () => {
      const found = await this.newsRepository.findBySlug(slug);
      if (!found || !found.isPublished) {
        return null;
      }
      return found;
    });

    if (!article) {
      throw new NotFoundException('Articulo no encontrado');
    }

    // Incrementar vistas en background (no bloquea la respuesta)
    this.newsRepository.incrementViewCount(article.id).catch(() => {});

    return article;
  }

  async create(dto: CreateArticleDto, authorId: string) {
    const slug = this.generateSlug(dto.title);

    const data: Prisma.ArticleCreateInput = {
      title: dto.title,
      slug,
      summary: dto.summary,
      content: dto.content,
      imageUrl: dto.imageUrl,
      videoUrl: dto.videoUrl,
      source: dto.source,
      sourceUrl: dto.sourceUrl,
      isPublished: dto.isPublished ?? false,
      isFeatured: dto.isFeatured ?? false,
      isBreaking: dto.isBreaking ?? false,
      publishedAt: dto.isPublished ? new Date() : null,
      author: { connect: { id: authorId } },
      category: { connect: { id: dto.categoryId } },
    };

    const article = await this.newsRepository.create(data);

    // Invalidar caches de listados
    await this.invalidateListCaches();

    return article;
  }

  async update(id: string, dto: UpdateArticleDto) {
    const article = await this.newsRepository.findById(id);
    if (!article) {
      throw new NotFoundException('Articulo no encontrado');
    }

    const data: Prisma.ArticleUpdateInput = { ...dto };

    if (dto.title) {
      data.slug = this.generateSlug(dto.title);
    }
    if (dto.categoryId) {
      data.category = { connect: { id: dto.categoryId } };
      delete (data as Record<string, unknown>).categoryId;
    }
    if (dto.isPublished && !article.publishedAt) {
      data.publishedAt = new Date();
    }

    const updated = await this.newsRepository.update(id, data);

    // Invalidar caches
    await this.redisService.del(`news:article:${article.slug}`);
    if (dto.title) {
      await this.redisService.del(`news:article:${updated.slug}`);
    }
    await this.invalidateListCaches();

    return updated;
  }

  async delete(id: string) {
    const article = await this.newsRepository.findById(id);
    if (!article) {
      throw new NotFoundException('Articulo no encontrado');
    }

    await this.newsRepository.delete(id);

    // Invalidar caches
    await this.redisService.del(`news:article:${article.slug}`);
    await this.invalidateListCaches();

    return { message: 'Articulo eliminado' };
  }

  private generateSlug(title: string): string {
    const base = slugify(title, { lower: true, strict: true });
    const timestamp = Date.now().toString(36);
    return `${base}-${timestamp}`;
  }

  private async invalidateListCaches() {
    await this.redisService.delByPattern('news:list:*');
  }
}
