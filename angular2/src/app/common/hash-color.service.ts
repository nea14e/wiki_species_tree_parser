import {Service} from '@angular/core';

@Service()
export class HashColorService {

  private readonly COLORS_20 = [
    '#e57373', '#f06292', '#ba68c8', '#9575cd', '#7986cb',
    '#64b5f6', '#4fc3f7', '#4dd0e1', '#4db6ac', '#81c784',
    '#aed581', '#dce775', '#fff176', '#ffd54f', '#ffb74d',
    '#ff8a65', '#a1887f', '#90a4ae', '#78909c', '#b0bec5'
  ];

  stringToColor(value: string): string {
    const hash = this._hash(value);
    return this.COLORS_20[hash % this.COLORS_20.length];
  }

  private _hash(value: string): number {
    // Алгоритм djb2: стабильный и даёт хорошее распределение
    let hash = 5381;
    for (let i = 0; i < value.length; i++) {
      hash = ((hash << 5) + hash + value.charCodeAt(i)) | 0;
    }
    return Math.abs(hash);
  }
}
