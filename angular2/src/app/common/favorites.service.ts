import {Service, signal} from '@angular/core';
import {FavoritesItem} from '../models/favorites-item';
import {Item} from '../models/item';
import {Level} from '../models/level';
import {ItemizedCookieService} from './itemized-cookie.service';

@Service()
export class FavoritesService extends ItemizedCookieService<FavoritesItem> {

  private readonly favoritesCookieKey = 'favoriteItems';
  private _hasCookiePrivate = false;
  private _items = signal<FavoritesItem[]>([]);
  items = this._items.asReadonly();
  isFavoritesOpen = signal(false);

  constructor() {
    super();
    this._loadFavorites();
  }

  protected override _getCookieKey() {
    return "favoriteItems";
  }

  private _loadFavorites(): void {
    const items = this._loadItems();
    this._items.set(items);
    this._hasCookiePrivate = !!items;
  }

  hasCookie(): boolean {
    return this._hasCookiePrivate;
  }

  addItem(level: Level, item: Item): void {
    const itemsClone = [...this._items()];
    itemsClone.push({
      id: item.id,
      rank_for_language1: level.rank_for_language1,
      rank_latin: level.rank_latin,
      title_for_language1: item.title_for_language1,
      title_for_language2: item.title_for_language2,
      title_latin: item.title_latin,
      image_url: item.image_url,
      leaves_count: item.leaves_count
    } as FavoritesItem);

    this._saveItems(itemsClone);

    this._items.set(itemsClone);
    this._hasCookiePrivate = true;
    this.isFavoritesOpen.set(true);
  }

  deleteItem(idToDelete: number): void {
    let itemsClone = [...this._items()];
    itemsClone = itemsClone.filter(item => item.id !== idToDelete);

    this._saveItems(itemsClone);

    this._items.set(itemsClone);
  }

  isItemInFavorites(itemToCheck: Item): boolean {
    return this._items().some(item => item.id === itemToCheck.id);
  }
}
