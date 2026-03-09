import {
  Controller,
  Get,
  Post,
  Patch,
  Delete,
  Param,
  Query,
  Body,
  UseGuards,
} from '@nestjs/common';
import { ApiTags, ApiOperation, ApiBearerAuth } from '@nestjs/swagger';
import { Role } from '@prisma/client';
import { NewsService } from './news.service';
import { CreateArticleDto } from './dto/create-article.dto';
import { UpdateArticleDto } from './dto/update-article.dto';
import { QueryArticlesDto } from './dto/query-articles.dto';
import { Public } from '../../common/decorators/public.decorator';
import { CurrentUser } from '../../common/decorators/current-user.decorator';
import { Roles } from '../../common/decorators/roles.decorator';
import { RolesGuard } from '../../common/guards/roles.guard';

@ApiTags('news')
@Controller('news')
export class NewsController {
  constructor(private readonly newsService: NewsService) {}

  @Public()
  @Get()
  @ApiOperation({ summary: 'Listar articulos publicados (con paginacion y filtros)' })
  async findAll(@Query() query: QueryArticlesDto) {
    return this.newsService.findAll(query);
  }

  @Public()
  @Get(':slug')
  @ApiOperation({ summary: 'Obtener articulo por slug' })
  async findBySlug(@Param('slug') slug: string) {
    return this.newsService.findBySlug(slug);
  }

  @ApiBearerAuth()
  @UseGuards(RolesGuard)
  @Roles(Role.EDITOR, Role.ADMIN)
  @Post()
  @ApiOperation({ summary: 'Crear articulo (Editor/Admin)' })
  async create(
    @Body() dto: CreateArticleDto,
    @CurrentUser('id') authorId: string,
  ) {
    return this.newsService.create(dto, authorId);
  }

  @ApiBearerAuth()
  @UseGuards(RolesGuard)
  @Roles(Role.EDITOR, Role.ADMIN)
  @Patch(':id')
  @ApiOperation({ summary: 'Actualizar articulo (Editor/Admin)' })
  async update(@Param('id') id: string, @Body() dto: UpdateArticleDto) {
    return this.newsService.update(id, dto);
  }

  @ApiBearerAuth()
  @UseGuards(RolesGuard)
  @Roles(Role.ADMIN)
  @Delete(':id')
  @ApiOperation({ summary: 'Eliminar articulo (solo Admin)' })
  async delete(@Param('id') id: string) {
    return this.newsService.delete(id);
  }
}
