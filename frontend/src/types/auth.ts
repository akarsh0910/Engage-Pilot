// frontend/src/types/auth.ts

export interface User {
  id: string;
  email: string;
}

export interface AuthResponse {
  token: string;
  userId: string;
  workspaceId: string;
}