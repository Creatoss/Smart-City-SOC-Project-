import { NestFactory } from '@nestjs/core';
import { AppModule } from './app.module';

async function bootstrap() {
   try {
    console.log('🔄 Démarrage de l\'application...');
    
    const app = await NestFactory.create(AppModule, {
      logger: ['error', 'warn', 'log', 'debug', 'verbose'],
    });
    
    const port = process.env.PORT || 8083;
    
    // Démarrer le serveur avec timeout
    await app.listen(port);
    
    console.log(`✅ Service GraphQL Dashboard démarré avec succès !`);
    console.log(`📊 GraphQL: http://localhost:${port}/graphql`);
    console.log(`🎮 Playground: http://localhost:${port}/graphql`);
    
  } catch (error) {
    console.error('❌ Erreur lors du démarrage :', error);
    process.exit(1);
  }
}

// Gérer les promesses non catchées
process.on('unhandledRejection', (reason, promise) => {
  console.error('❌ Promesse non gérée :', reason);
});

process.on('uncaughtException', (error) => {
  console.error('❌ Exception non gérée :', error);
})

bootstrap();
