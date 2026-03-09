import { PrismaClient, Role } from '@prisma/client';
import * as bcrypt from 'bcrypt';
import slugify from 'slugify';

const prisma = new PrismaClient();

async function main() {
  console.log('Seeding database...');

  // ---- Crear usuario admin ----
  const adminPassword = await bcrypt.hash('Admin123!', 12);
  const admin = await prisma.user.upsert({
    where: { email: 'admin@newsmxtv.com' },
    update: {},
    create: {
      email: 'admin@newsmxtv.com',
      passwordHash: adminPassword,
      role: Role.ADMIN,
      profile: {
        create: { displayName: 'Administrador' },
      },
    },
  });

  // ---- Crear usuario editor ----
  const editorPassword = await bcrypt.hash('Editor123!', 12);
  const editor = await prisma.user.upsert({
    where: { email: 'editor@newsmxtv.com' },
    update: {},
    create: {
      email: 'editor@newsmxtv.com',
      passwordHash: editorPassword,
      role: Role.EDITOR,
      profile: {
        create: { displayName: 'Editor Principal' },
      },
    },
  });

  // ---- Categorias ----
  const categoriesData = [
    { name: 'Nacional', description: 'Noticias de Mexico', sortOrder: 1 },
    { name: 'Internacional', description: 'Noticias del mundo', sortOrder: 2 },
    { name: 'Deportes', description: 'Noticias deportivas', sortOrder: 3 },
    { name: 'Entretenimiento', description: 'Espectaculos y cultura', sortOrder: 4 },
    { name: 'Tecnologia', description: 'Ciencia y tecnologia', sortOrder: 5 },
    { name: 'Economia', description: 'Finanzas y negocios', sortOrder: 6 },
    { name: 'Politica', description: 'Noticias politicas', sortOrder: 7 },
    { name: 'Salud', description: 'Salud y bienestar', sortOrder: 8 },
  ];

  const categories = [];
  for (const cat of categoriesData) {
    const category = await prisma.category.upsert({
      where: { slug: slugify(cat.name, { lower: true, strict: true }) },
      update: {},
      create: {
        name: cat.name,
        slug: slugify(cat.name, { lower: true, strict: true }),
        description: cat.description,
        sortOrder: cat.sortOrder,
      },
    });
    categories.push(category);
  }

  // ---- Articulos de ejemplo ----
  const articlesData = [
    {
      title: 'Mexico impulsa nueva reforma energetica',
      summary: 'El gobierno federal presento una nueva iniciativa para modernizar el sector energetico.',
      content: 'El presidente de Mexico presento ante el Congreso una nueva reforma energetica que busca...',
      categoryIndex: 0,
      isPublished: true,
      isFeatured: true,
      isBreaking: false,
    },
    {
      title: 'Seleccion Mexicana clasifica al Mundial 2026',
      summary: 'Con una victoria contundente, el Tri asegura su lugar en la Copa del Mundo.',
      content: 'La Seleccion Mexicana de futbol logro su clasificacion al Mundial 2026 tras vencer...',
      categoryIndex: 2,
      isPublished: true,
      isFeatured: true,
      isBreaking: true,
    },
    {
      title: 'Avances en inteligencia artificial transforman la industria',
      summary: 'Nuevas herramientas de IA estan revolucionando multiples sectores productivos.',
      content: 'Los ultimos avances en inteligencia artificial generativa estan transformando la manera en que...',
      categoryIndex: 4,
      isPublished: true,
      isFeatured: false,
      isBreaking: false,
    },
  ];

  for (const article of articlesData) {
    const slug = slugify(article.title, { lower: true, strict: true });
    await prisma.article.upsert({
      where: { slug },
      update: {},
      create: {
        title: article.title,
        slug,
        summary: article.summary,
        content: article.content,
        authorId: editor.id,
        categoryId: categories[article.categoryIndex].id,
        isPublished: article.isPublished,
        isFeatured: article.isFeatured,
        isBreaking: article.isBreaking,
        publishedAt: article.isPublished ? new Date() : null,
      },
    });
  }

  console.log('Seed completed.');
  console.log(`Admin: admin@newsmxtv.com / Admin123!`);
  console.log(`Editor: editor@newsmxtv.com / Editor123!`);
}

main()
  .catch((e) => {
    console.error(e);
    process.exit(1);
  })
  .finally(async () => {
    await prisma.$disconnect();
  });
