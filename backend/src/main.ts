import { NestFactory } from '@nestjs/core';
import { ValidationPipe, Logger } from '@nestjs/common';
import { SwaggerModule, DocumentBuilder } from '@nestjs/swagger';
import helmet from 'helmet';
import * as compression from 'compression';
import { AppModule } from './app.module';

async function bootstrap() {
  const app = await NestFactory.create(AppModule);
  const logger = new Logger('Bootstrap');

  // Seguridad
  app.use(helmet());
  app.use(compression());
  app.enableCors({
    origin: process.env.CORS_ORIGINS?.split(',') || '*',
    credentials: true,
  });

  // Prefijo global de la API
  app.setGlobalPrefix('api/v1');

  // Validacion global
  app.useGlobalPipes(
    new ValidationPipe({
      whitelist: true,
      forbidNonWhitelisted: true,
      transform: true,
      transformOptions: { enableImplicitConversion: true },
    }),
  );

  // Swagger (solo en desarrollo)
  if (process.env.NODE_ENV !== 'production') {
    const config = new DocumentBuilder()
      .setTitle('News MX TV API')
      .setDescription('API REST para la aplicacion de noticias News MX TV')
      .setVersion('1.0')
      .addBearerAuth()
      .addTag('auth', 'Autenticacion y sesiones')
      .addTag('users', 'Gestion de usuarios y perfiles')
      .addTag('news', 'Articulos de noticias')
      .addTag('categories', 'Categorias de noticias')
      .addTag('bookmarks', 'Articulos guardados')
      .build();
    const document = SwaggerModule.createDocument(app, config);
    SwaggerModule.setup('api/docs', app, document);
  }

  const port = process.env.PORT || 3000;
  await app.listen(port);
  logger.log(`Servidor corriendo en puerto ${port}`);
  logger.log(`Swagger disponible en http://localhost:${port}/api/docs`);
}

bootstrap();
