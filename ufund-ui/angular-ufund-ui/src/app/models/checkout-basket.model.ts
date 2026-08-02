import { Need } from './need.model';

export interface CheckoutBasket {
    user_id: string;
    need_ids: string[];
    quantities: number[];
}

export interface BasketItem {
    need: Need;
    quantity: number;
}
