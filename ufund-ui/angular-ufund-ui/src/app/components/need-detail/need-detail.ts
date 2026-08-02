/**
 * @author Sahil Bachu
 */
import { Component, OnInit } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { NeedsService } from '../../services/needs';
import { BasketService } from '../../services/basket';
import { AuthService } from '../../services/auth';
import { NeedImageService } from '../../services/need-image';
import { Need, remainingQuantity } from '../../models/need.model';

@Component({
  selector: 'app-need-detail',
  standalone: false,
  templateUrl: './need-detail.html',
  styleUrls: ['./need-detail.css']
})
export class NeedDetailComponent implements OnInit {

  readonly remainingQuantity = remainingQuantity;

  need: Need | null = null;
  loading = true;
  notFound = false;
  addQuantityDesired = 1;
  toastMessage = '';

  
  hasImage = false;
  imageChecked = false;    
  generatingImage = false;
  imageMessage = '';
  imageTimestamp = Date.now(); 

  constructor(
    private route: ActivatedRoute,
    private router: Router,
    private needsService: NeedsService,
    private basketService: BasketService,
    private authService: AuthService,
    private needImageService: NeedImageService
  ) { }

  ngOnInit(): void {
    if (!this.authService.isLoggedIn()) {
      this.router.navigate(['/login']);
      return;
    }

    const id = this.route.snapshot.paramMap.get('id');
    if (!id) {
      this.notFound = true;
      this.loading = false;
      return;
    }

    this.needsService.getNeed(id).subscribe({
      next: (need) => {
        this.need = need;
        this.loading = false;
        const rem = remainingQuantity(need);
        this.addQuantityDesired = rem < 1 ? 1 : Math.min(Math.max(1, this.addQuantityDesired), rem);
      },
      error: () => { this.notFound = true; this.loading = false; }
    });
  }

  get isAvailable(): boolean {
    return !!this.need && remainingQuantity(this.need) > 0;
  }

  get maxAddQuantity(): number {
    return this.need ? Math.max(1, remainingQuantity(this.need)) : 1;
  }

  get isAdmin(): boolean {
    return this.authService.isAdmin();
  }

  increment(): void {
    const max = this.need ? remainingQuantity(this.need) : 0;
    if (this.addQuantityDesired < max) this.addQuantityDesired++;
  }

  decrement(): void { if (this.addQuantityDesired > 1) this.addQuantityDesired--; }

  onAddQuantityChange(value: number): void {
    if (!this.need) return;
    const max = remainingQuantity(this.need);
    if (!Number.isFinite(value)) {
      this.addQuantityDesired = 1;
      return;
    }
    const v = Math.floor(value);
    this.addQuantityDesired = Math.min(Math.max(1, v), Math.max(1, max));
  }

  addToBasket(): void {
    if (!this.need) return;
    const qty = Math.min(this.addQuantityDesired, remainingQuantity(this.need));
    this.basketService.addToBasket(this.need, qty).subscribe({
      next: () => {
        this.toastMessage = `Added ${qty}x ${this.need!.name} to basket`;
        setTimeout(() => this.toastMessage = '', 3000);
      },
      error: (err) => console.error(err)
    });
  }

  getImageUrl(): string {
    if (!this.need) return '';
    return `${this.needImageService.getImageUrl(this.need.id)}?t=${this.imageTimestamp}`;
  }

  onImageLoad(): void {
    this.hasImage = true;
    this.imageChecked = true;
  }

  onImageError(): void {
    this.hasImage = false;
    this.imageChecked = true;
  }

  generateImage(): void {
    if (!this.need) return;
    this.generatingImage = true;
    this.imageMessage = '';
    this.needImageService.generateImage(this.need.id).subscribe({
      next: () => {
        this.generatingImage = false;
        this.hasImage = true;
        this.imageChecked = true;
        this.imageTimestamp = Date.now(); // forces <img> to re-request
      },
      error: (err) => {
        this.generatingImage = false;
        if (err.status === 409) {
          this.imageMessage = 'Image already exists.';
          this.hasImage = true;
          this.imageTimestamp = Date.now();
        } else {
          this.imageMessage = 'Failed to generate image. Please try again.';
        }
      }
    });
  }
}
