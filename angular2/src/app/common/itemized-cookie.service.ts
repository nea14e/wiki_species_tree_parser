import {inject} from '@angular/core';
import {CookieOptions, CookieService} from 'ngx-cookie';

export abstract class ItemizedCookieService<TItem extends object> {

  private _cookieService = inject(CookieService);

  protected abstract _getCookieKey(): string;

  protected _loadItems() {
    const items: TItem[] = [];
    let i = 0;
    while (true) {
      const key = this._getCookieKey() + i;
      if (!this._cookieService.hasKey(key)) {
        break;
      }
      const item = this._cookieService.getObject(key);
      items.push(item as TItem);
      i++;
    }
    return items;
  }

  protected _saveItems(items: TItem[], options?: CookieOptions) {
    if (!options) {
      options = {expires: '2999-12-31'};
    }

    this._clearItems();

    let i = 0;
    for (const item of items) {
      const key = this._getCookieKey() + i;
      this._cookieService.putObject(key, item, options);
      i++;
    }
  }

  protected _clearItems() {
    let i = 0;
    while (true) {
      const key = this._getCookieKey() + i;
      if (!this._cookieService.hasKey(key)) {
        break;
      }
      this._cookieService.remove(key);
      i++;
    }
  }
}
