import { IsOptional, IsString, IsBoolean } from 'class-validator';
import { ApiPropertyOptional } from '@nestjs/swagger';
import { PaginationDto } from '../../../common/dto/pagination.dto';

export class QueryArticlesDto extends PaginationDto {
  @ApiPropertyOptional({ description: 'Filtrar por slug de categoria' })
  @IsOptional()
  @IsString()
  category?: string;

  @ApiPropertyOptional({ description: 'Buscar por texto en titulo o resumen' })
  @IsOptional()
  @IsString()
  search?: string;

  @ApiPropertyOptional({ description: 'Solo articulos destacados' })
  @IsOptional()
  @IsBoolean()
  featured?: boolean;

  @ApiPropertyOptional({ description: 'Solo noticias de ultima hora' })
  @IsOptional()
  @IsBoolean()
  breaking?: boolean;
}
