import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { User } from '../../models/user.model';
import { UserService } from '../../services/user.service';

@Component({
  selector: 'app-user-list',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink],
  templateUrl: './user-list.component.html'
})
export class UserListComponent implements OnInit {
  users: User[] = [];
  searchName = '';
  loading = false;
  errorMessage = '';

  constructor(private userService: UserService) {}

  ngOnInit(): void {
    this.load();
  }

  load(): void {
    this.loading = true;
    this.errorMessage = '';

    this.userService.list({ name: this.searchName }).subscribe({
      next: (users) => {
        this.users = users;
        this.loading = false;
      },
      error: (error) => {
        this.errorMessage = error.error?.error ?? 'Não foi possível carregar os usuários.';
        this.loading = false;
      }
    });
  }

  remove(id: number): void {
    const confirmed = window.confirm('Deseja realmente excluir este usuário?');

    if (!confirmed) {
      return;
    }

    this.userService.delete(id).subscribe({
      next: () => this.load(),
      error: (error) => {
        this.errorMessage = error.error?.error ?? 'Não foi possível excluir o usuário.';
      }
    });
  }
}