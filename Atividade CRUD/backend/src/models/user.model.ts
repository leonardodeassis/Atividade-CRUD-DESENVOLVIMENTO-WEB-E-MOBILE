export interface User {
  id: number;
  name: string;
  email: string;
  age: number | null;
  status: boolean;
  create_at: Date;
}

export interface CreateUserDTO {
  name: string;
  email: string;
  age?: number | null;
  status?: boolean;
}

export interface UpdateUserDTO {
  name: string;
  email: string;
  age?: number | null;
  status?: boolean;
}

export interface UserFilters {
  name?: string;
  status?: boolean;
}