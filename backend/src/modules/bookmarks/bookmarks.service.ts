import { Injectable, ConflictException, NotFoundException } from '@nestjs/common';
import { BookmarksRepository } from './bookmarks.repository';
import { RedisService } from '../redis/redis.service';

const BOOKMARKS_CACHE_TTL = 300; // 5 min

@Injectable()
export class BookmarksService {
  constructor(
    private readonly bookmarksRepository: BookmarksRepository,
    private readonly redisService: RedisService,
  ) {}

  async findByUser(userId: string, page: number = 1, limit: number = 20) {
    const cacheKey = `bookmarks:${userId}:${page}:${limit}`;
    return this.redisService.getOrSet(cacheKey, BOOKMARKS_CACHE_TTL, () =>
      this.bookmarksRepository.findByUser(userId, page, limit),
    );
  }

  async toggle(userId: string, articleId: string) {
    const existing = await this.bookmarksRepository.findOne(userId, articleId);

    if (existing) {
      await this.bookmarksRepository.delete(userId, articleId);
      await this.invalidateUserCache(userId);
      return { bookmarked: false, message: 'Bookmark eliminado' };
    }

    await this.bookmarksRepository.create(userId, articleId);
    await this.invalidateUserCache(userId);
    return { bookmarked: true, message: 'Articulo guardado' };
  }

  async remove(userId: string, articleId: string) {
    const existing = await this.bookmarksRepository.findOne(userId, articleId);
    if (!existing) {
      throw new NotFoundException('Bookmark no encontrado');
    }

    await this.bookmarksRepository.delete(userId, articleId);
    await this.invalidateUserCache(userId);
    return { message: 'Bookmark eliminado' };
  }

  private async invalidateUserCache(userId: string) {
    await this.redisService.delByPattern(`bookmarks:${userId}:*`);
  }
}
