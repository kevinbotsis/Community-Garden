/**
 * @author Sahil Bachu
 */
import { Component, OnDestroy, OnInit } from '@angular/core';
import { BasketService } from '../../services/basket';
import { AuthService } from '../../services/auth';
import { BasketItem } from '../../models/checkout-basket.model';
import { Receipt } from '../../models/receipt.model';
import { ReceiptService } from '../../services/receipt';
import { Router } from '@angular/router';

@Component({
  selector: 'app-basket',
  standalone: false,
  templateUrl: './basket.html',
  styleUrls: ['./basket.css']
})
export class BasketComponent implements OnInit, OnDestroy {

  basket: BasketItem[] = [];
  showReview = false;

  confirmAction: (() => void) | null = null;
  confirmMessage: string = '';
  confirmButton: string = '';
  confirmDanger: boolean = false;
  showConfirm = false;

  private refreshInterval: ReturnType<typeof setInterval> | undefined;

  constructor(
    private basketService: BasketService,
    private authService: AuthService,
    private receiptService: ReceiptService,
    private router: Router
  ) { }

  ngOnInit(): void {
    if (!this.authService.isLoggedIn() || this.authService.isAdmin()) {
      this.router.navigate(['/login']);
      return;
    }
    this.loadBasket();
    this.refreshInterval = setInterval(() => {
      if (!this.showReview) {
        this.loadBasket();
      }
    }, 3000);
  }

  ngOnDestroy(): void {
    if (this.refreshInterval) {
      clearInterval(this.refreshInterval);
    }
  }

  loadBasket(): void {
    this.basketService.getBasket().subscribe({
      next: (items) => this.basket = items,
      error: (err) => console.error(err)
    });
  }

  get basketTotal(): number {
    return this.basket.reduce((sum, item) => sum + (item.need.cost * item.quantity), 0);
  }

  private askConfirm(message: string, button: string, danger: boolean, action: () => void): void {
    this.confirmMessage = message;
    this.confirmAction = action;
    this.confirmButton = button;
    this.confirmDanger = danger;
    this.showConfirm = true;
  }

  onConfirmed(): void {
    this.showConfirm = false;
    const fn = this.confirmAction;
    this.confirmAction = null;
    if (fn) {
      fn();
    }
  }

  onCancelled(): void {
    this.showConfirm = false;
    this.confirmAction = null;
  }

  removeFromBasket(item: BasketItem): void {
    this.askConfirm(`Remove all ${item.need.name} from the basket?`, "Remove", true, () => {
      this.basketService.removeFromBasket(item).subscribe({
        next: () => this.loadBasket(),
        error: (err) => console.error(err)
      });
    });
  }

  addOne(item: BasketItem): void {
    this.basketService.addToBasket(item.need, 1).subscribe({
      next: () => this.loadBasket(),
      error: (err) => console.error(err)
    });
  }

  removeOne(item: BasketItem): void {
    if (item.quantity <= 1) {
      this.removeFromBasket(item);
      return;
    }

    this.basketService.removeFromBasket(item, 1).subscribe({
      next: () => this.loadBasket(),
      error: (err) => console.error(err)
    });
  }

  startCheckout(): void {
    this.showReview = true;
  }

  cancelCheckout(): void {
    this.showReview = false;
  }

  confirmCheckout(): void {
    // Check if any checkout items are greater than the number necessary to fulfill.
    // If there are any, send a warning.

    var overflowAny: boolean = false;
    var overflowMsg: string = "Some item(s) in your checkout will overflow the desired quantity. Are you sure you want to continue?";
    for (var i = 0; i < this.basket.length; i++) {
      var item = this.basket[i];
      var toOverflow = item.need.quantity_desired - item.need.quantity_met;
      var extra = item.quantity - toOverflow;
      if (extra > 0) {
        overflowAny = true;
        overflowMsg += "\n" + item.need.name + ": " + extra + " more than necessary.";
      }
    }

    if (overflowAny) this.askConfirm(overflowMsg, "Checkout", false, () => this.okActuallyCheckout());
    else this.okActuallyCheckout();
  }

  okActuallyCheckout(): void {
    console.log("Thank you for shopping at Walmart.");
    const receipt: Receipt = {
      items: this.basket.map(item => ({
        name: item.need.name,
        cost: item.need.cost,
        quantity: item.quantity,
        subtotal: item.need.cost * item.quantity
      })),
      total: this.basketTotal,
      timestamp: new Date(),
      username: this.authService.getUsername() || 'Guest'
    };
    this.receiptService.saveReceipt(receipt);

    this.basketService.checkout().subscribe({
      next: () => {
        this.router.navigate(['/receipt']);
      },
      error: (err) => {
        console.error(err);
        this.showReview = false;
      }
    });
  }

  goBack(): void {
    this.router.navigate(['/needs']);
  }
}
