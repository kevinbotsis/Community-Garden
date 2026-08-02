/**
 * @author Sahil Bachu
 */
import { Component, OnInit } from '@angular/core';
import { HttpErrorResponse } from '@angular/common/http';
import { Router } from '@angular/router';
import { AuthService } from '../../services/auth';
import { User } from '../../models/user.model';

@Component({
  selector: 'app-account',
  standalone: false,
  templateUrl: './account.html',
  styleUrls: ['./account.css']
})
export class AccountComponent implements OnInit {

  user: User | null = null;
  editName = '';
  editUsername = '';
  newPassword = '';
  showPassword = false;

  addingTotp = false;
  removingTotp = false;
  hasTotpActive?: boolean = undefined;
  totpSecretUrl: string | null = null;
  totpCode: number = 0;

  errorMessage: string | null = null;
  errorComponents: string[] | null = null;
  successMessage: string | null = null;

  // Confirm dialog stuff.
  confirmAction: (() => void) | null = null;
  confirmMessage = '';
  confirmDanger = false;
  showConfirm = false;

  constructor(
    private authService: AuthService,
    private router: Router
  ) { }

  ngOnInit(): void {
    if (!this.authService.isLoggedIn()) {
      this.router.navigate(['/login']);
      return;
    }
    this.loadUser();
  }

  loadUser(): void {
    this.user = this.authService.getUser();
    if (this.user) {
      this.editName = this.user.name;
      this.editUsername = this.user.username;
    }

    // Load if we're using TOTP or not.
    // Perhaps a bit clumsy, but it's whatever.
    this.authService.hasTotp().subscribe({
      next: (val) => this.hasTotpActive = val,
      error: (err) => this.setError("Error determining 2FA status.", err)
    });
  }

  saveProfile(): void {
    this.errorMessage = '';
    this.successMessage = '';

    if (!this.editName.trim()) {
      this.errorMessage = 'Name is required.';
      return;
    }
    if (!this.editUsername.trim()) {
      this.errorMessage = 'Username is required.';
      return;
    }
    if (this.editUsername.trim().length < 3) {
      this.errorMessage = 'Username must be at least 3 characters.';
      return;
    }
    if (this.newPassword.trim() && this.newPassword.trim().length < 4) {
      this.errorMessage = 'Password must be at least 4 characters.';
      return;
    }

    if (!this.user) {
      this.setError('An error occurred, please refresh the page and try again.', null);
      return;
    }

    if (this.user.username === 'ADMIN' && this.editUsername.trim() !== 'ADMIN') {
      this.errorMessage = 'Admin username cannot be changed.';
      return;
    }

    const updated: User = {
      id: this.user.id,
      name: this.editName ? this.editName.trim() : this.user.name,
      username: this.editUsername ? this.editUsername.trim() : this.user.username,
      password: this.newPassword ? this.newPassword : this.user.password
    };

    this.authService.updateUser(updated).subscribe({
      next: (u) => {
        this.user = u;
        this.editName = u.name;
        this.editUsername = u.username;
        this.newPassword = '';
        this.addingTotp = false;
        this.totpSecretUrl = null;
        this.removingTotp = false;
        this.successMessage = 'Profile updated successfully.';
      },
      error: (err: HttpErrorResponse) => this.setError('Failed to update profile.', err)
    });

    if (this.removingTotp) {
      this.authService.removeTotp().subscribe({
        next: () => this.hasTotpActive = false,
        error: (err: HttpErrorResponse) => this.setError('Failed to update profile.', err)
      });
    } else if (this.addingTotp) {
      this.authService.finishTotp(this.totpCode).subscribe({
        next: () => this.hasTotpActive = true,
        error: (err: HttpErrorResponse) => this.setError('Failed to update profile.', err)
      });
    }
  }

  private makeUrlFromSecret(secret: string): string {
    return `otpauth://totp/ufund:${this.user?.username}?secret=${secret}`;
  }

  setupTotp(): void {
    // Get a secret key from the server and display it as a QR code.
    this.addingTotp = true;
    this.authService.startTotp().subscribe({
      next: (key) => this.totpSecretUrl = this.makeUrlFromSecret(key),
      error: (err) => {
        this.addingTotp = false;
        alert(JSON.stringify(err));
        this.setError("Failed to initiate 2FA request.", err);
      }
    });
  }
  removeTotp(): void {
    this.askConfirm("Are you sure you want to remove 2FA from your account?", () => {
      this.removingTotp = true;
      this.saveProfile();
    }, true);
  }

  // Copied from CupboardComponent
  private setError(message: string, err: { status: number, error: any } | null) {
    this.successMessage = null;
    this.errorMessage = message;
    if (err != null && err.status != 500 && err.error != undefined) this.errorComponents = err.error;
    else this.errorComponents = null;
    console.error(this.errorMessage, err);
  }

  // Also copied from CupboardComponent
  private askConfirm(message: string, action: () => void, danger = false): void {
    this.confirmMessage = message;
    this.confirmAction = action;
    this.confirmDanger = danger;
    this.showConfirm = true;
  }

  onConfirmed(): void {
    this.showConfirm = false;
    const fn = this.confirmAction;
    this.confirmAction = null;
    if (fn) fn();
  }

  onCancelled(): void {
    this.showConfirm = false;
    this.confirmAction = null;
  }
}
