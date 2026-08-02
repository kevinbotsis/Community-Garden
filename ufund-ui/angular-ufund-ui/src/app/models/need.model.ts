export type NeedPriority = 'LOW' | 'MEDIUM' | 'HIGH' | 'URGENT';

export interface Need {
    id: string;
    name: string;
    cost: number;
    quantity_desired: number;

    quantity_met : number;
    priority: NeedPriority;
    category: string | null;
    description: string | null;
    lastUpdateTime?: number;
}

// just for easy visualization so the user doesnt have to do math
export function remainingQuantity(n: Need): number {
    return Math.max(0, n.quantity_desired - n.quantity_met);
}
