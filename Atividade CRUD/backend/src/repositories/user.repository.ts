import pool from '../config/database';
import { CreateUserDTO, UpdateUserDTO, User, UserFilters } from '../models/user.model';

export async function findAll(filters: UserFilters = {}): Promise<User[]> {
  let query = 'SELECT * FROM users WHERE 1=1';
  const values: unknown[] = [];

  if (filters.name) {
    values.push(`%${filters.name}%`);
    query += ` AND name ILIKE $${values.length}`;
  }

  if (filters.status !== undefined) {
    values.push(filters.status);
    query += ` AND status = $${values.length}`;
  }

  query += ' ORDER BY id';

  const result = await pool.query<User>(query, values);
  return result.rows;
}

export async function findById(id: number): Promise<User | null> {
  const result = await pool.query<User>(
    'SELECT * FROM users WHERE id = $1',
    [id]
  );

  return result.rows[0] ?? null;
}

export async function findByEmail(email: string): Promise<User | null> {
  const result = await pool.query<User>(
    'SELECT * FROM users WHERE LOWER(email) = LOWER($1)',
    [email]
  );

  return result.rows[0] ?? null;
}

export async function create(data: CreateUserDTO): Promise<User> {
  const { name, email, age = null, status = true } = data;

  const result = await pool.query<User>(
    `INSERT INTO users (name, email, age, status)
     VALUES ($1, $2, $3, $4)
     RETURNING *`,
    [name, email, age, status]
  );

  return result.rows[0];
}

export async function update(id: number, data: UpdateUserDTO): Promise<User | null> {
  const { name, email, age = null, status = true } = data;

  const result = await pool.query<User>(
    `UPDATE users
     SET name = $1,
         email = $2,
         age = $3,
         status = $4
     WHERE id = $5
     RETURNING *`,
    [name, email, age, status, id]
  );

  return result.rows[0] ?? null;
}

export async function remove(id: number): Promise<boolean> {
  const result = await pool.query(
    'DELETE FROM users WHERE id = $1',
    [id]
  );

  return result.rowCount === 1;
}