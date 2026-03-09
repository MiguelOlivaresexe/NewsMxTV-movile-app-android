import { Injectable, NotFoundException, ConflictException } from '@nestjs/common';
import slugify from 'slugify';
import { CategoriesRepository } from './categories.repository';
import { RedisService } from '../redis/redis.service';

const CATEGORIES_CACHE_TTL = 3600; // 1 hora

@Injectable()
export class CategoriesService {
  constructor(
    private readonly categoriesRepository: CategoriesRepository,
    private readonly redisService: RedisService,
  ) {}

  async findAll() {
    return this.redisService.getOrSet('categories:all', CATEGORIES_CACHE_TTL, () =>
      this.categoriesRepository.findAll(),
    );
  }

  async findBySlug(slug: string) {
    return this.redisService.getOrSet(`categories:${slug}`, CATEGORIES_CACHE_TTL, async () => {
      const category = await this.categoriesRepository.findBySlug(slug);
      if (!category) {
        throw new NotFoundException('Categoria no encontrada');
      }
      return category;
    });
  }

  async create(data: { name: string; description?: string; iconUrl?: string }) {
    const slug = slugify(data.name, { lower: true, strict: true });

    const existing = await this.categoriesRepository.findBySlug(slug);
    if (existing) {
      throw new ConflictException('Ya existe una categoria con ese nombre');
    }

    const category = await this.categoriesRepository.create({ ...data, slug });
    await this.invalidateCache();
    return category;
  }

  async update(id: string, data: { name?: string; description?: string; iconUrl?: string; isActive?: boolean; sortOrder?: number }) {
    const category = await this.categoriesRepository.findById(id);
    if (!category) {
      throw new NotFoundException('Categoria no encontrada');
    }

    const updateData = { ...data } as Record<string, unknown>;
    if (data.name) {
      updateData.slug = slugify(data.name, { lower: true, strict: true });
    }

    const updated = await this.categoriesRepository.update(id, updateData as typeof data & { slug?: string });
    await this.invalidateCache();
    return updated;
  }

  private async invalidateCache() {
    await this.redisService.delByPattern('categories:*');
  }
}
