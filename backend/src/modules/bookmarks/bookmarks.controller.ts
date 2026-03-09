import { Controller, Get, Post, Delete, Param, Query } from '@nestjs/common';
import { ApiTags, ApiOperation, ApiBearerAuth } from '@nestjs/swagger';
import { BookmarksService } from './bookmarks.service';
import { CurrentUser } from '../../common/decorators/current-user.decorator';
import { PaginationDto } from '../../common/dto/pagination.dto';

@ApiTags('bookmarks')
@ApiBearerAuth()
@Controller('bookmarks')
export class BookmarksController {
  constructor(private readonly bookmarksService: BookmarksService) {}

  @Get()
  @ApiOperation({ summary: 'Listar articulos guardados del usuario' })
  async findAll(
    @CurrentUser('id') userId: string,
    @Query() pagination: PaginationDto,
  ) {
    return this.bookmarksService.findByUser(userId, pagination.page, pagination.limit);
  }

  @Post(':articleId')
  @ApiOperation({ summary: 'Agregar/quitar bookmark (toggle)' })
  async toggle(
    @CurrentUser('id') userId: string,
    @Param('articleId') articleId: string,
  ) {
    return this.bookmarksService.toggle(userId, articleId);
  }

  @Delete(':articleId')
  @ApiOperation({ summary: 'Eliminar bookmark' })
  async remove(
    @CurrentUser('id') userId: string,
    @Param('articleId') articleId: string,
  ) {
    return this.bookmarksService.remove(userId, articleId);
  }
}
