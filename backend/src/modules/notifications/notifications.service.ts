import { Injectable, Logger } from '@nestjs/common';
import { PrismaService } from '../prisma/prisma.service';
import { FirebaseService } from './firebase.service';
import { RegisterDeviceDto, SendNotificationDto } from './dto/notification.dto';

@Injectable()
export class NotificationsService {
  private readonly logger = new Logger(NotificationsService.name);

  constructor(
    private prisma: PrismaService,
    private firebase: FirebaseService,
  ) {}

  async registerDevice(userId: string, dto: RegisterDeviceDto) {
    return this.prisma.deviceToken.upsert({
      where: { token: dto.token },
      create: {
        userId,
        token: dto.token,
        platform: dto.platform ?? 'android',
      },
      update: {
        userId,
        isActive: true,
        platform: dto.platform ?? 'android',
      },
    });
  }

  async unregisterDevice(token: string) {
    await this.prisma.deviceToken.updateMany({
      where: { token },
      data: { isActive: false },
    });
  }

  async sendToUser(userId: string, title: string, body: string, data?: Record<string, string>) {
    const devices = await this.prisma.deviceToken.findMany({
      where: { userId, isActive: true },
      select: { token: true },
    });

    if (devices.length === 0) return;

    const tokens = devices.map((d) => d.token);
    const failedTokens = await this.firebase.sendToMultiple(tokens, title, body, data);

    // Desactivar tokens invalidos
    if (failedTokens.length > 0) {
      await this.prisma.deviceToken.updateMany({
        where: { token: { in: failedTokens } },
        data: { isActive: false },
      });
    }
  }

  async sendToAll(dto: SendNotificationDto) {
    const data: Record<string, string> = {};
    if (dto.articleSlug) data.articleSlug = dto.articleSlug;
    if (dto.imageUrl) data.imageUrl = dto.imageUrl;

    // Si hay topic, enviar a topic
    if (dto.topic) {
      await this.firebase.sendToTopic(dto.topic, dto.title, dto.body, data);
      return { sent: true, method: 'topic', topic: dto.topic };
    }

    // Si no, enviar a todos los dispositivos activos (en lotes de 500)
    const devices = await this.prisma.deviceToken.findMany({
      where: { isActive: true },
      select: { token: true },
    });

    const tokens = devices.map((d) => d.token);
    const allFailed: string[] = [];

    for (let i = 0; i < tokens.length; i += 500) {
      const batch = tokens.slice(i, i + 500);
      const failed = await this.firebase.sendToMultiple(batch, dto.title, dto.body, data);
      allFailed.push(...failed);
    }

    // Limpiar tokens invalidos
    if (allFailed.length > 0) {
      await this.prisma.deviceToken.updateMany({
        where: { token: { in: allFailed } },
        data: { isActive: false },
      });
    }

    this.logger.log(`Notificacion enviada a ${tokens.length - allFailed.length}/${tokens.length} dispositivos`);
    return { sent: true, method: 'multicast', total: tokens.length, failed: allFailed.length };
  }

  async sendBreakingNews(articleId: string) {
    const article = await this.prisma.article.findUnique({
      where: { id: articleId },
      select: { title: true, slug: true, summary: true, imageUrl: true },
    });

    if (!article) return;

    return this.sendToAll({
      title: 'ULTIMA HORA',
      body: article.title,
      articleSlug: article.slug,
      imageUrl: article.imageUrl ?? undefined,
      topic: 'breaking_news',
    });
  }
}
