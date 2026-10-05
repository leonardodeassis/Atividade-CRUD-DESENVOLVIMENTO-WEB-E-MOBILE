import express, { NextFunction, Request, Response } from 'express';
import cors from 'cors';
import userRoutes from './routes/user.routes';

const app = express();

app.use(cors());
app.use(express.json());

app.get('/api/health', (_req, res) => {
  res.json({ status: 'ok' });
});

app.use('/api', userRoutes);

app.use((err: Error, _req: Request, res: Response, _next: NextFunction) => {
  console.error(err);

  const message = err.message || 'Erro interno no servidor';

  if (
    message.includes('Já existe') ||
    message.includes('obrigatório') ||
    message.includes('deve') ||
    message.includes('válido') ||
    message.includes('não encontrado')
  ) {
    const status = message.includes('não encontrado') ? 404 : 400;
    res.status(status).json({ error: message });
    return;
  }

  if (message.includes('duplicate key')) {
    res.status(409).json({ error: 'Já existe um usuário com os dados informados' });
    return;
  }

  res.status(500).json({ error: 'Erro interno no servidor' });
});

export default app;