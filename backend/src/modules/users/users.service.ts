import { Injectable, NotFoundException } from '@nestjs/common';
import { UsersRepository } from './users.repository';
import { RedisService } from '../redis/redis.service';
import { UpdateProfileDto } from './dto/update-profile.dto';

const USER_CACHE_TTL = 900; // 15 minutos

@Injectable()
export class UsersService {
  constructor(
    private readonly usersRepository: UsersRepository,
    private readonly redisService: RedisService,
  ) {}

  async getProfile(userId: string) {
    return this.redisService.getOrSet(`user:${userId}`, USER_CACHE_TTL, async () => {
      const user = await this.usersRepository.findById(userId);
      if (!user) {
        throw new NotFoundException('Usuario no encontrado');
      }
      const { passwordHash, ...profile } = user;
      return profile;
    });
  }

  async updateProfile(userId: string, dto: UpdateProfileDto) {
    const user = await this.usersRepository.findById(userId);
    if (!user) {
      throw new NotFoundException('Usuario no encontrado');
    }

    const profile = await this.usersRepository.updateProfile(userId, dto);

    // Invalidar cache
    await this.redisService.del(`user:${userId}`);

    return profile;
  }
}
