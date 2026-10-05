import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { User } from '../../models/user.model';
import { UserService } from '../../services/user.service';

@Component({
  selector: 'app-user-form',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink],
  templateUrl: './user-form.component.html'
})
export class UserFormComponent implements OnInit {
  user: User = {
    name: '',
    email: '',
    age: null,
    status: true
  };

  id?: number;
  loading = false;
  saving = false;
  errorMessage = '';

  constructor(
    private userService: UserService,
    private route: ActivatedRoute,
    private router: Router
  ) {}

  ngOnInit(): void {
    const paramId = this.route.snapshot.paramMap.get('id');

    if (paramId) {
      this.id = Number(paramId);
      this.loadUser();
    }
  }

  loadUser(): void {
    this.loading = true;

    this.userService.getById(this.id!).subscribe({
      next: (user) => {
        this.user = {
          ...user,
          age: user.age ?? null,
          status: user.status ?? true
        };
        this.loading = false;
      },
      error: (error) => {
        this.errorMessage = error.error?.error ?? 'Não foi possível carregar o usuário.';
        this.loading = false;
      }
    });
  }

  save(): void {
    this.errorMessage = '';
    this.saving = true;

    const request = this.id
      ? this.userService.update(this.id, this.user)
      : this.userService.create(this.user);

    request.subscribe({
      next: () => this.router.navigate(['/']),
      error: (error) => {
        this.errorMessage = error.error?.error ?? 'Não foi possível salvar o usuário.';
        this.saving = false;
      }
    });
  }
}