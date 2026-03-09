import { Injectable } from '@nestjs/common';
import { PrismaService } from '../prisma/prisma.service';

@Injectable()
export class BookmarksRepository {
  constructor(private readonly prisma: PrismaService) {}

  async findByUser(userId: string, page: number, limit: number) {
    const skip = (page - 1) * limit;

    const [items, total] = await Promise.all([
      this.prisma.bookmark.findMany({
        where: { userId },
        include: {
          article: {
            select: {
              id: true,
              title: true,
              slug: true,
              summary: true,
              imageUrl: true,
              publishedAt: true,
              category: { select: { name: true, slug: true } },
            },
          },
        },
        orderBy: { createdAt: 'desc' },
        skip,
        take: limit,
      }),
      this.prisma.bookmark.count({ where: { userId } }),
    ]);

    return {
      items: items.map((b) => ({ ...b.article, bookmarkId: b.id, bookmarkedAt: b.createdAt })),
      meta: { total, page, limit, totalPages: Math.ceil(total / limit) },
    };
  }

  async findOne(userId: string, articleId: string) {
    return this.prisma.bookmark.findUnique({
      where: { userId_articleId: { userId, articleId } },
    });
  }

  async create(userId: string, articleId: string) {
    return this.prisma.bookmark.create({
      data: { userId, articleId },
    });
  }

  async delete(userId: string, articleId: string) {
    return this.prisma.bookmark.delete({
      where: { userId_articleId: { userId, articleId } },
    });
  }
}
