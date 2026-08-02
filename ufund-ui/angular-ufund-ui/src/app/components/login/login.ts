/**
 * @author Sahil Bachu
 */
import { Component } from '@angular/core';
import { HttpErrorResponse } from '@angular/common/http';
import { Router } from '@angular/router';
import { AuthService } from '../../services/auth';

@Component({
  selector: 'app-login',
  standalone: false,
  templateUrl: './login.html',
  styleUrls: ['./login.css']
})
export class LoginComponent {

  username: string = '';
  password: string = '';
  totpCode: number = 0;

  errorMessage: string | null = null;
  errorComponents: string[] | null = null;
  successMessage: string | null = null;

  isCreatingUser: boolean = false;
  showPassword: boolean = false;

  showTotpBox: boolean = false;

  constructor(
    private authService: AuthService,
    private router: Router
  ) { }

  onLogin(): void {
    this.errorMessage = '';
    this.successMessage = '';

    if (!this.username.trim()) {
      this.errorMessage = 'Please enter a username.';
      return;
    }

    if (!this.password.trim()) {
      this.errorMessage = 'Please enter a password.';
      return;
    }

    this.authService.login(this.username.trim(), this.password, this.showTotpBox ? this.totpCode : null).subscribe({
      next: () => {
        if (this.authService.isAdmin()) {
          this.router.navigate(['/cupboard']);
        } else {
          this.router.navigate(['/needs']);
        }
      },
      error: (err: HttpErrorResponse) => {
        if (err.status == 417) {
          // Expectation failed. This means we need to also include a 2FA code.
          this.showTotpBox = true;
          this.successMessage = 'Please enter the code from your authenticator app.';
        } else this.setError('Login failed. Please check your credentials.', null)
      }
    });
  }

  toggleCreateUser(): void {
    this.isCreatingUser = !this.isCreatingUser;
    this.errorMessage = '';
    this.successMessage = '';
  }

  togglePasswordVisibility(): void {
    this.showPassword = !this.showPassword;
  }

  onCreateUser(): void {
    this.errorMessage = '';
    this.successMessage = '';

    const trimmedUser = this.username.trim();
    const trimmedPass = this.password.trim();

    this.authService.createUser(trimmedUser, trimmedPass).subscribe({
      next: () => {
        this.authService.login(trimmedUser, trimmedPass, null).subscribe({
          next: () => {
            if (this.authService.isAdmin()) {
              this.router.navigate(['/cupboard']);
            } else {
              this.router.navigate(['/needs']);
            }
          },
          error: () => {
            // Should this be a different error message? -KG
            this.successMessage = 'Account created! Please log in.';
            this.password = '';
            this.isCreatingUser = false;
          }
        });
      },
      error: (err: HttpErrorResponse) => this.setError('Cannot create account.', err)
    });
  }

  // Copied from CupboardComponent
  setError(message: string, err: { status: number, error: any } | null) {
    this.errorMessage = message;
    if (err != null && err.status != 500 && err.error != undefined) this.errorComponents = err.error;
    else this.errorComponents = null;
    console.error(this.errorMessage, err);
  }
}
