/**
 * @author Sahil Bachu, Levi Haley
 */
import { Component, OnDestroy, OnInit } from '@angular/core';
import { NeedsService } from '../../services/needs';
import { NeedImageService } from '../../services/need-image';
import { AuthService } from '../../services/auth';
import { Need, NeedPriority, remainingQuantity } from '../../models/need.model';
import { Router } from '@angular/router';

@Component({
  selector: 'app-cupboard',
  standalone: false,
  templateUrl: './cupboard.html',
  styleUrls: ['./cupboard.css']
})
export class CupboardComponent implements OnInit, OnDestroy {

  readonly remainingQuantity = remainingQuantity;
  readonly priorityOptions: NeedPriority[] = ['LOW', 'MEDIUM', 'HIGH', 'URGENT'];

  needs: Need[] = [];
  searchTerm = '';
  newNeed: Need = {
    id: '0',
    name: '',
    cost: 0,
    quantity_desired: 0,
    quantity_met: 0,
    priority: 'LOW',
    category: '',
    description: ''
  };
  editingNeed: Need | null = null;
  deletedNeeds: Need[] = [];

  errorMessage: string | null = null;
  errorComponents: string[] | null = null;

  confirmAction: (() => void) | null = null;
  confirmMessage = '';
  confirmDanger = false;
  showConfirm = false;
  
  imageStatus: { [id: string]: 'loaded' | 'none' } = {};
  generatingImage: { [id: string]: boolean } = {};
  imageBust: { [id: string]: number } = {};

  private refreshInterval: ReturnType<typeof setInterval> | undefined;
  private waitForInput: ReturnType<typeof setTimeout> | undefined;

  constructor(
    private needsService: NeedsService,
    private needImageService: NeedImageService,
    private authService: AuthService,
    private router: Router
  ) { }

  ngOnInit(): void {
    if (!this.authService.isAdmin()) {
      this.router.navigate(['/login']);
      return;
    }
    this.reloadAll();
    this.refreshInterval = setInterval(() => {
        if (!this.editingNeed) {
          if (this.searchTerm.trim()) {
            this.search();
          } else {
            this.reloadAll();
          }
        }
      }, 3000);    }
  ngOnDestroy(): void {
    if (this.refreshInterval) clearInterval(this.refreshInterval);
  }

  reloadAll(): void {
    this.loadNeeds();
    this.loadDeletedNeeds();
  }

  loadNeeds(): void {
    this.needsService.getAllNeeds().subscribe({
      next: (needs) => this.needs = needs,
      error: (err) => {
        if (err.status === 404) this.needs = [];
        else this.setError('Failed to load needs', err);
      }
    });
  }

  search(): void {
    if (!this.searchTerm.trim()) {
      this.loadNeeds();
      this.loadDeletedNeeds();
      return;
    }
    const term = this.searchTerm.toLowerCase();
    this.needsService.searchNeeds(term).subscribe({
      next: (needs) => this.needs = needs,
      error: (err) => console.error(err)
    });
    this.needsService.getDeletedNeeds().subscribe({
      next: (needs) => this.deletedNeeds = needs.filter(n => n.name.toLowerCase().includes(term)),
      error: (err) => {
        if (err.status === 404) this.deletedNeeds = [];
        else console.error(err);
      }
    });
  }

  loadDeletedNeeds(): void {
    this.needsService.getDeletedNeeds().subscribe({
      next: (needs) => this.deletedNeeds = needs,
      error: (err) => {
        if (err.status === 404) this.deletedNeeds = [];
        else this.setError('Failed to load deleted needs', err);
      }
    });
  }

  addNeed(): void {
    this.needsService.createNeed(this.newNeed).subscribe({
      next: () => {
        this.reloadAll();
        this.newNeed = {
          id: '0',
          name: '',
          cost: 0,
          quantity_desired: 0,
          quantity_met: 0,
          priority: 'LOW',
          category: '',
          description: ''
        };
      },
      error: (err) => this.setError('Failed to add need', err)
    });
  }

  startEdit(need: Need): void {
    this.editingNeed = { ...need };
  }

  saveEdit(): void {
    if (!this.editingNeed) return;
    this.needsService.updateNeed(this.editingNeed).subscribe({
      next: () => { this.reloadAll(); this.editingNeed = null; },
      error: (err) => this.setError('Failed to update need', err)
    });
  }

  cancelEdit(): void {
    this.editingNeed = null;
  }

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

  deleteNeed(id: string): void {
    this.askConfirm('Delete this need? It can be restored later.', () => {
      this.needsService.deleteNeed(id).subscribe({
        next: () => this.reloadAll(),
        error: (err) => this.setError('Failed to delete need', err)
      });
    }, true);
  }

  restoreNeed(id: string): void {
    this.needsService.restoreNeed(id).subscribe({
      next: () => this.reloadAll(),
      error: (err) => this.setError('Failed to restore need', err)
    });
  }

  hardDeleteNeed(id: string): void {
    this.askConfirm('Permanently erase this need? This cannot be undone.', () => {
      this.needsService.hardDeleteNeed(id).subscribe({
        next: () => this.reloadAll(),
        error: (err) => this.setError('Failed to permanently delete need', err)
      });
    }, true);
  }
//image stuff

  getImageUrl(needId: string): string {
    const base = this.needImageService.getImageUrl(needId);
    const t = this.imageBust[needId];
    return t ? `${base}?t=${t}` : base;
  }

  onImageLoad(needId: string): void {
    this.imageStatus[needId] = 'loaded';
  }

  onImageError(needId: string): void {
    this.imageStatus[needId] = 'none';
  }

  generateImage(needId: string): void {
    this.generatingImage[needId] = true;
    this.needImageService.generateImage(needId).subscribe({
      next: () => {
        this.generatingImage[needId] = false;
        this.imageBust[needId] = Date.now();
        this.imageStatus[needId] = 'loaded';
      },
      error: (err) => {
        this.generatingImage[needId] = false;
        if (err.status === 409) {
          // Already exists
          this.imageBust[needId] = Date.now();
          this.imageStatus[needId] = 'loaded';
        } else this.setError('Failed to generate image', err);
      }
    });
  }

  autoFillCost(): void {
  if (this.newNeed.name.length > 2) {
    this.needsService.generateCost(this.newNeed.name).subscribe({
      next: (val) => this.newNeed.cost = Number(val) || 0,
      error: (err) => console.error("Failed to generate cost", err)
    });
  }
}

  autoFillDescription(): void {
    if(this.newNeed.name.length > 2 && this.newNeed.category){
      this.needsService.generateDescription(this.newNeed.name, this.newNeed.category).subscribe({
        next: (val) => this.newNeed.description = val,
        error: (err) => console.error("Description generate failed", err)
      });
    }
  }

  onNameInput(): void {
    clearTimeout(this.waitForInput);
    this.waitForInput = setTimeout(() => {
      this.autoFillCost();
      this.autoFillDescription();
    }, 500);
  }

  onCategoryInput(): void {
    clearTimeout(this.waitForInput);
    this.waitForInput = setTimeout(() => {
      this.autoFillDescription();
    }, 500);
  }

  setError(message: string, err: { status: number, error: any }) {
    this.errorMessage = message;
    if (err.status != 500 && err.error != undefined) this.errorComponents = err.error;
    else this.errorComponents = null;
    console.error(this.errorMessage, err);
  }
}
