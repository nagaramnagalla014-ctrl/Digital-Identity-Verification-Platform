export interface User {
  id: number;
  email: string;
  firstName: string;
  lastName: string;
  phone?: string;
  role: 'CUSTOMER' | 'OPERATOR' | 'ADMIN';
  active: boolean;
  emailVerified: boolean;
  createdAt: string;
}

export interface LoginRequest { email: string; password: string; }
export interface RegisterRequest { firstName: string; lastName: string; email: string; password: string; phone?: string; }
export interface JwtResponse {
  token: string; userId: number; email: string;
  firstName: string; lastName: string; role: string;
}
