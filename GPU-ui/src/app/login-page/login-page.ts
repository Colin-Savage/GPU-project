import { Component } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';

@Component({
  imports: [FormsModule, RouterLink],
  selector: 'app-login-page',
  styleUrl: './login-page.css',
  templateUrl: './login-page.html',
})
export class LoginPage {
  email = 'trader@example.com';
  password = 'demo1234';

  constructor(private readonly router: Router) {}

  submit(): void {
    void this.router.navigate(['/dashboard']);
  }
}
