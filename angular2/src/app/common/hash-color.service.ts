import {Service} from '@angular/core';

@Service()
export class HashColorService {

  private readonly COLORS_20 = [
    '#8af424', '#8d50c6', '#ba68c8', '#9575cd',
    '#7986cb', '#126a16', '#ffb74d', '#b0bec5',
    '#64b5f6', '#4fc3f7', '#4dd0e1', '#4db6ac',
    '#aed581', '#dce775', '#fff176', '#ffd54f',
    '#4a6a2f', '#a1887f', '#90a4ae', '#78909c',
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
