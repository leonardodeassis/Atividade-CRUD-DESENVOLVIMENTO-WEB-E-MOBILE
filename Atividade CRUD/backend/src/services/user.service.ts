import * as userRepository from '../repositories/user.repository';
import { CreateUserDTO, UpdateUserDTO, User, UserFilters } from '../models/user.model';

export async function listUsers(filters: UserFilters): Promise<User[]> {
  return userRepository.findAll(filters);
}

export async function getUser(id: number): Promise<User> {
  const user = await userRepository.findById(id);

  if (!user) {
    throw new Error('Usuário não encontrado');
  }

  return user;
}

export async function createUser(data: CreateUserDTO): Promise<User> {
  validateUser(data);

  const existingUser = await userRepository.findByEmail(data.email);

  if (existingUser) {
    throw new Error('Já existe um usuário cadastrado com este e-mail');
  }

  return userRepository.create({
    ...data,
    name: data.name.trim(),
    email: data.email.trim().toLowerCase(),
    status: data.status ?? true
  });
}

export async function updateUser(id: number, data: UpdateUserDTO): Promise<User> {
  validateUser(data);

  const existingUser = await userRepository.findById(id);

  if (!existingUser) {
    throw new Error('Usuário não encontrado');
  }

  const userWithEmail = await userRepository.findByEmail(data.email);

  if (userWithEmail && userWithEmail.id !== id) {
    throw new Error('Já existe outro usuário cadastrado com este e-mail');
  }

  const updatedUser = await userRepository.update(id, {
    ...data,
    name: data.name.trim(),
    email: data.email.trim().toLowerCase(),
    status: data.status ?? true
  });

  if (!updatedUser) {
    throw new Error('Não foi possível atualizar o usuário');
  }

  return updatedUser;
}

export async function deleteUser(id: number): Promise<void> {
  const existingUser = await userRepository.findById(id);

  if (!existingUser) {
    throw new Error('Usuário não encontrado');
  }

  const deleted = await userRepository.remove(id);

  if (!deleted) {
    throw new Error('Não foi possível excluir o usuário');
  }
}

function validateUser(data: CreateUserDTO | UpdateUserDTO): void {
  const name = data.name?.trim();
  const email = data.email?.trim();

  if (!name) {
    throw new Error('O nome é obrigatório');
  }

  if (name.length > 100) {
    throw new Error('O nome deve possuir no máximo 100 caracteres');
  }

  if (!email) {
    throw new Error('O e-mail é obrigatório');
  }

  if (email.length > 100) {
    throw new Error('O e-mail deve possuir no máximo 100 caracteres');
  }

  const emailPattern = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;

  if (!emailPattern.test(email)) {
    throw new Error('Informe um e-mail válido');
  }

  if (data.age !== undefined && data.age !== null) {
    if (!Number.isInteger(data.age)) {
      throw new Error('A idade deve ser um número inteiro');
    }

    if (data.age < 0 || data.age > 150) {
      throw new Error('A idade deve estar entre 0 e 150');
    }
  }
}