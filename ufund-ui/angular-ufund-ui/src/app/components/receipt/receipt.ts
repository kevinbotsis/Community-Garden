/**
 * @author Sahil Bachu
 */
import { Component, OnInit } from '@angular/core';
import { Router } from '@angular/router';
import { AuthService } from '../../services/auth';
import { ReceiptService } from '../../services/receipt';
import { Receipt } from '../../models/receipt.model';

@Component({
  selector: 'app-receipt',
  standalone: false,
  templateUrl: './receipt.html',
  styleUrls: ['./receipt.css']
})
export class ReceiptComponent implements OnInit {

  receipt: Receipt | null = null;

  constructor(
    private receiptService: ReceiptService,
    private authService: AuthService,
    private router: Router
  ) { }

  ngOnInit(): void {
    if (!this.authService.isLoggedIn() || this.authService.isAdmin()) {
      this.router.navigate(['/login']);
      return;
    }
    this.receipt = this.receiptService.receipt;
  }

  goToNeeds(): void {
    this.receiptService.clearReceipt();
    this.router.navigate(['/needs']);
  }
}
