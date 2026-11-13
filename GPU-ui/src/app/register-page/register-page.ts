import { Component } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';

@Component({
  imports: [FormsModule, RouterLink],
  selector: 'app-register-page',
  styleUrl: './register-page.css',
  templateUrl: './register-page.html',
})
export class RegisterPage {
  name = 'Demo Trader';
  email = 'trader@example.com';
  password = 'demo1234';

  constructor(private readonly router: Router) {}

  submit(): void {
    void this.router.navigate(['/dashboard']);
  }
}
