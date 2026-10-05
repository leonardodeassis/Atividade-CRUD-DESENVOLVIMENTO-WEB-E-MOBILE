import { Request, Response } from 'express';
import * as userService from '../services/user.service';

export async function index(req: Request, res: Response): Promise<void> {
  const { name, status } = req.query;
  const filters: { name?: string; status?: boolean } = {};

  if (name) {
    filters.name = String(name);
  }

  if (status !== undefined) {
    const statusValue = String(status);

    if (statusValue !== 'true' && statusValue !== 'false') {
      res.status(400).json({ error: 'O filtro status deve ser true ou false' });
      return;
    }

    filters.status = statusValue === 'true';
  }

  const users = await userService.listUsers(filters);
  res.json(users);
}

export async function show(req: Request, res: Response): Promise<void> {
  const id = Number(req.params.id);

  if (!Number.isInteger(id) || id <= 0) {
    res.status(400).json({ error: 'ID inválido' });
    return;
  }

  const user = await userService.getUser(id);
  res.json(user);
}

export async function store(req: Request, res: Response): Promise<void> {
  const user = await userService.createUser(req.body);
  res.status(201).json(user);
}

export async function update(req: Request, res: Response): Promise<void> {
  const id = Number(req.params.id);

  if (!Number.isInteger(id) || id <= 0) {
    res.status(400).json({ error: 'ID inválido' });
    return;
  }

  const user = await userService.updateUser(id, req.body);
  res.json(user);
}

export async function destroy(req: Request, res: Response): Promise<void> {
  const id = Number(req.params.id);

  if (!Number.isInteger(id) || id <= 0) {
    res.status(400).json({ error: 'ID inválido' });
    return;
  }

  await userService.deleteUser(id);
  res.status(204).send();
}