import { Controller, Post, Delete, Body, Param, HttpCode, HttpStatus } from '@nestjs/common';
import { ApiTags, ApiBearerAuth, ApiOperation } from '@nestjs/swagger';
import { NotificationsService } from './notifications.service';
import { RegisterDeviceDto, SendNotificationDto } from './dto/notification.dto';
import { CurrentUser } from '../../common/decorators/current-user.decorator';
import { Roles } from '../../common/decorators/roles.decorator';
import { Role } from '@prisma/client';

@ApiTags('Notifications')
@ApiBearerAuth()
@Controller('notifications')
export class NotificationsController {
  constructor(private readonly notificationsService: NotificationsService) {}

  @Post('device')
  @ApiOperation({ summary: 'Registrar token FCM del dispositivo' })
  async registerDevice(
    @CurrentUser('id') userId: string,
    @Body() dto: RegisterDeviceDto,
  ) {
    return this.notificationsService.registerDevice(userId, dto);
  }

  @Delete('device/:token')
  @HttpCode(HttpStatus.NO_CONTENT)
  @ApiOperation({ summary: 'Desregistrar token FCM' })
  async unregisterDevice(@Param('token') token: string) {
    await this.notificationsService.unregisterDevice(token);
  }

  @Post('send')
  @Roles(Role.ADMIN, Role.EDITOR)
  @ApiOperation({ summary: 'Enviar notificacion push (admin/editor)' })
  async sendNotification(@Body() dto: SendNotificationDto) {
    return this.notificationsService.sendToAll(dto);
  }

  @Post('breaking/:articleId')
  @Roles(Role.ADMIN, Role.EDITOR)
  @ApiOperation({ summary: 'Enviar notificacion de breaking news' })
  async sendBreaking(@Param('articleId') articleId: string) {
    return this.notificationsService.sendBreakingNews(articleId);
  }
}
