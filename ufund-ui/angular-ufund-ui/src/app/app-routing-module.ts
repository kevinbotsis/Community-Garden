import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';
import { LoginComponent } from './components/login/login';
import { BasketComponent } from './components/basket/basket';
import { NeedsComponent } from './components/needs/needs';
import { CupboardComponent } from './components/cupboard/cupboard';
import { NeedDetailComponent } from './components/need-detail/need-detail';
import { AccountComponent } from './components/account/account';
import { ReceiptComponent } from './components/receipt/receipt';

const routes: Routes = [
  { path: '', redirectTo: '/login', pathMatch: 'full' },
  { path: 'login', component: LoginComponent },
  { path: 'basket', component: BasketComponent },
  { path: 'receipt', component: ReceiptComponent },
  { path: 'needs/:id', component: NeedDetailComponent },
  { path: 'needs', component: NeedsComponent },
  { path: 'cupboard', component: CupboardComponent },
  { path: 'account', component: AccountComponent },
];

@NgModule({
  imports: [RouterModule.forRoot(routes)],
  exports: [RouterModule]
})
export class AppRoutingModule { }
