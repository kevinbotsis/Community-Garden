/**
 * @author Sahil Bachu
 */
import { Injectable } from '@angular/core';
import { Receipt } from '../models/receipt.model';

@Injectable({
  providedIn: 'root'
})
export class ReceiptService {
  private _receipt: Receipt | null = null;

  get receipt(): Receipt | null {
    return this._receipt;
  }

  saveReceipt(receipt: Receipt): void {
    this._receipt = receipt;
  }

  clearReceipt(): void {
    this._receipt = null;
  }
}
