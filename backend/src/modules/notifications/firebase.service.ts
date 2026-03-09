import { Injectable, Logger, OnModuleInit } from '@nestjs/common';
import { ConfigService } from '@nestjs/config';
import * as admin from 'firebase-admin';

@Injectable()
export class FirebaseService implements OnModuleInit {
  private readonly logger = new Logger(FirebaseService.name);

  constructor(private config: ConfigService) {}

  onModuleInit() {
    const projectId = this.config.get<string>('FIREBASE_PROJECT_ID');
    const clientEmail = this.config.get<string>('FIREBASE_CLIENT_EMAIL');
    const privateKey = this.config.get<string>('FIREBASE_PRIVATE_KEY');

    if (!projectId || !clientEmail || !privateKey) {
      this.logger.warn('Firebase credentials no configuradas - notificaciones deshabilitadas');
      return;
    }

    if (!admin.apps.length) {
      admin.initializeApp({
        credential: admin.credential.cert({
          projectId,
          clientEmail,
          privateKey: privateKey.replace(/\\n/g, '\n'),
        }),
      });
      this.logger.log('Firebase Admin SDK inicializado');
    }
  }

  get isInitialized(): boolean {
    return admin.apps.length > 0;
  }

  async sendToDevice(token: string, title: string, body: string, data?: Record<string, string>): Promise<boolean> {
    if (!this.isInitialized) return false;

    try {
      await admin.messaging().send({
        token,
        notification: { title, body },
        data: data ?? {},
        android: {
          priority: 'high',
          notification: {
            channelId: 'news_channel',
            sound: 'default',
          },
        },
      });
      return true;
    } catch (error: any) {
      if (error?.code === 'messaging/registration-token-not-registered') {
        this.logger.warn(`Token invalido: ${token.substring(0, 20)}...`);
        return false;
      }
      this.logger.error(`Error enviando notificacion: ${error.message}`);
      return false;
    }
  }

  async sendToTopic(topic: string, title: string, body: string, data?: Record<string, string>): Promise<boolean> {
    if (!this.isInitialized) return false;

    try {
      await admin.messaging().send({
        topic,
        notification: { title, body },
        data: data ?? {},
        android: {
          priority: 'high',
          notification: {
            channelId: 'news_channel',
            sound: 'default',
          },
        },
      });
      return true;
    } catch (error: any) {
      this.logger.error(`Error enviando a topic ${topic}: ${error.message}`);
      return false;
    }
  }

  async sendToMultiple(tokens: string[], title: string, body: string, data?: Record<string, string>): Promise<string[]> {
    if (!this.isInitialized || tokens.length === 0) return [];

    const failedTokens: string[] = [];

    // Firebase sendEachForMulticast para lotes
    const message = {
      notification: { title, body },
      data: data ?? {},
      android: {
        priority: 'high' as const,
        notification: {
          channelId: 'news_channel',
          sound: 'default',
        },
      },
      tokens,
    };

    try {
      const response = await admin.messaging().sendEachForMulticast(message);
      response.responses.forEach((resp, idx) => {
        if (!resp.success) {
          failedTokens.push(tokens[idx]);
        }
      });
    } catch (error: any) {
      this.logger.error(`Error en sendToMultiple: ${error.message}`);
    }

    return failedTokens;
  }
}
