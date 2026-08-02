/**
 * @author Sahil Bachu
 */
import { Component, OnDestroy, OnInit } from '@angular/core';
import { NeedsService } from '../../services/needs';
import { NeedImageService } from '../../services/need-image';
import { BasketService } from '../../services/basket';
import { AuthService } from '../../services/auth';
import { Need, remainingQuantity } from '../../models/need.model';
import { Router } from '@angular/router';

@Component({
  selector: 'app-needs',
  standalone: false,
  templateUrl: './needs.html',
  styleUrls: ['./needs.css']
})
export class NeedsComponent implements OnInit, OnDestroy {

  readonly remainingQuantity = remainingQuantity;

  needs: Need[] = [];
  searchTerm: string = '';
  addQuantities: Map<string, number> = new Map();
  toastMessage = '';
  
  imageStatus: { [id: string]: 'loaded' | 'none' } = {};
  private refreshInterval: ReturnType<typeof setInterval> | undefined;

  constructor(
    private needsService: NeedsService,
    private needImageService: NeedImageService,
    private basketService: BasketService,
    private authService: AuthService,
    private router: Router
  ) { }

  ngOnInit(): void {
    if (!this.authService.isLoggedIn() || this.authService.isAdmin()) {
      this.router.navigate(['/login']);
      return;
    }
    this.loadNeeds();
    this.refreshInterval = setInterval(() => {
      if (this.searchTerm.trim()) {
        this.search();
      } else {
        this.loadNeeds();
      }
    }, 3000);
  }

  ngOnDestroy(): void {
    if (this.refreshInterval) {
      clearInterval(this.refreshInterval);
    }
  }

  loadNeeds(): void {
    this.needsService.getAllNeeds().subscribe({
      next: (needs) => this.needs = needs.filter(n => remainingQuantity(n) > 0),
      error: (err) => console.error(err)
    });
  }

  getAddQuantityDesired(need: Need): number {
    const max = remainingQuantity(need);
    if (max < 1) return 1;
    const raw = this.addQuantities.get(need.id) ?? 1;
    return Math.min(Math.max(1, raw), max);
  }

  increment(need: Need): void {
    const max = remainingQuantity(need);
    const next = Math.min(this.getAddQuantityDesired(need) + 1, max);
    this.addQuantities.set(need.id, next);
  }

  decrement(need: Need): void {
    const current = this.getAddQuantityDesired(need);
    if (current > 1) {
      this.addQuantities.set(need.id, current - 1);
    }
  }

  setQuantityDesired(need: Need, value: number): void {
    const max = remainingQuantity(need);
    const v = Number.isFinite(value) ? Math.floor(value) : 1;
    const clamped = Math.min(Math.max(1, v), Math.max(1, max));
    this.addQuantities.set(need.id, clamped);
  }

  search(): void {
    if (!this.searchTerm.trim()) {
      this.loadNeeds();
      return;
    }
    this.needsService.searchNeeds(this.searchTerm).subscribe({
      next: (needs) => this.needs = needs.filter(n => remainingQuantity(n) > 0),
      error: (err) => console.error(err)
    });
  }

  getImageUrl(needId: string): string {
    return this.needImageService.getImageUrl(needId);
  }

  onImageLoad(needId: string): void {
    this.imageStatus[needId] = 'loaded';
  }

  onImageError(needId: string): void {
    this.imageStatus[needId] = 'none';
  }

  addToBasket(need: Need): void {
    const quantity_desired = Math.min(this.getAddQuantityDesired(need), remainingQuantity(need));
    this.basketService.addToBasket(need, quantity_desired).subscribe({
      next: () => {
        this.toastMessage = `Added ${quantity_desired}x ${need.name} to basket`;
        setTimeout(() => this.toastMessage = '', 3000);
      },
      error: (err) => console.error(err)
    });
  }
}
