import { NgModule, provideBrowserGlobalErrorListeners } from '@angular/core';

import { BrowserModule } from '@angular/platform-browser';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { HttpClientModule } from '@angular/common/http';

import { CookieService } from 'ngx-cookie-service';

import { AppRoutingModule } from './app-routing-module';
import { App } from './app';

import { LoginComponent } from './components/login/login';
import { CupboardComponent } from './components/cupboard/cupboard';
import { BasketComponent } from './components/basket/basket';
import { NeedsComponent } from './components/needs/needs';
import { NeedDetailComponent } from './components/need-detail/need-detail';
import { AccountComponent } from './components/account/account';
import { ReceiptComponent } from './components/receipt/receipt';
import { HeaderComponent } from './components/header/header';
import { ConfirmModalComponent } from './components/confirm-modal/confirm-modal';
import { QRCodeComponent } from 'angularx-qrcode';

@NgModule({
  declarations: [
    App,
    LoginComponent,
    CupboardComponent,
    BasketComponent,
    NeedsComponent,
    NeedDetailComponent,
    AccountComponent,
    ReceiptComponent,
  ],
  imports: [
    BrowserModule,
    CommonModule,
    HttpClientModule,
    FormsModule,
    AppRoutingModule,
    HeaderComponent,
    ConfirmModalComponent,
    QRCodeComponent
  ],
  providers: [
    provideBrowserGlobalErrorListeners(),
    CookieService
  ],
  bootstrap: [App]
})
export class AppModule { }
