export interface User {
  id?: number;
  name: string;
  email: string;
  age?: number | null;
  status?: boolean;
  create_at?: string;
}