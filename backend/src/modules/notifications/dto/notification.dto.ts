import { IsString, IsOptional } from 'class-validator';
import { ApiProperty } from '@nestjs/swagger';

export class RegisterDeviceDto {
  @ApiProperty({ description: 'FCM token del dispositivo' })
  @IsString()
  token: string;

  @ApiProperty({ required: false, default: 'android' })
  @IsOptional()
  @IsString()
  platform?: string;
}

export class SendNotificationDto {
  @ApiProperty({ description: 'Titulo de la notificacion' })
  @IsString()
  title: string;

  @ApiProperty({ description: 'Cuerpo de la notificacion' })
  @IsString()
  body: string;

  @ApiProperty({ required: false, description: 'Slug del articulo (para deep link)' })
  @IsOptional()
  @IsString()
  articleSlug?: string;

  @ApiProperty({ required: false, description: 'URL de imagen' })
  @IsOptional()
  @IsString()
  imageUrl?: string;

  @ApiProperty({ required: false, description: 'Topic FCM (ej: breaking_news)' })
  @IsOptional()
  @IsString()
  topic?: string;
}
