export interface Specification {
  id?: number;
  name: string;
  amount: number;
}

export interface Document {
  id?: number;
  number: string;
  date: string;
  amount: number;
  note?: string;
  specifications: Specification[];
}

