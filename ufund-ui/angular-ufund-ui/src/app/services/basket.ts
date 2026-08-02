/**
 * @author Sahil Bachu
 */
import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, forkJoin, of, throwError } from 'rxjs';
import { catchError, map, switchMap } from 'rxjs/operators';
import { Need } from '../models/need.model';
import { BasketItem, CheckoutBasket } from '../models/checkout-basket.model';
import { AuthService } from './auth';
import { NeedsService } from './needs';

@Injectable({
  providedIn: 'root'
})
export class BasketService {
  private apiUrl = 'http://localhost:8080/checkout-basket';

  constructor(
    private http: HttpClient,
    private authService: AuthService,
    private needsService: NeedsService
  ) { }

  private get requestOptions() {
    return {
      headers: {
        'Session-Key': this.authService.getSessionKey() || ''
      }
    };
  }

  private get userId(): string {
    return this.authService.getUserId() || '0';
  }

  private getEmptyBasket(): CheckoutBasket {
    return {
      user_id: this.userId,
      need_ids: [],
      quantities: []
    };
  }

  private getCheckoutBasket(): Observable<CheckoutBasket | null> {
    return this.http.get<CheckoutBasket>(`${this.apiUrl}/${this.userId}`, this.requestOptions).pipe(
      catchError((error) => {
        if (error.status === 404) {
          return of(null);
        }

        return throwError(() => error);
      })
    );
  }

  private createCheckoutBasket(): Observable<CheckoutBasket> {
    return this.http.post<CheckoutBasket>(this.apiUrl, this.getEmptyBasket(), this.requestOptions);
  }

  private updateCheckoutBasket(basket: CheckoutBasket): Observable<CheckoutBasket> {
    return this.http.put<CheckoutBasket>(`${this.apiUrl}/update`, basket, this.requestOptions);
  }

  private mapBasketItems(basket: CheckoutBasket): Observable<BasketItem[]> {
    if (basket.need_ids.length === 0) {
      return of([]);
    }

    return forkJoin(
      basket.need_ids.map((needId, index) =>
        this.needsService.getNeed(needId).pipe(
          map((need) => ({
            need,
            quantity: basket.quantities[index]
          })),
          catchError(() => of(null))
        )
      )
    ).pipe(
      map(items => items.filter((item): item is BasketItem => item !== null))
    );
  }

  getBasket(): Observable<BasketItem[]> {
    return this.getCheckoutBasket().pipe(
      switchMap((basket) => {
        if (!basket) {
          return of([]);
        }

        return this.mapBasketItems(basket);
      })
    );
  }

  addToBasket(need: Need, quantity: number = 1): Observable<CheckoutBasket> {
    return this.http.put<CheckoutBasket>(`${this.apiUrl}/add`, {
      need,
      quantity
    }, this.requestOptions);
  }

  removeFromBasket(item: BasketItem, quantity: number = item.quantity): Observable<void> {
    return this.http.put<CheckoutBasket>(`${this.apiUrl}/remove`, {
      need: item.need,
      quantity
    }, this.requestOptions).pipe(
      map(() => void 0)
    );
  }

  checkout(): Observable<void> {
    return this.http.put<void>(`${this.apiUrl}/${this.userId}/checkout`, {}, this.requestOptions);
  }
}