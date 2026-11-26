import {ProdDbWarningResponse} from './prod-db-warning-response';

export class AdminList<TItem> extends ProdDbWarningResponse {
  items: TItem[] = [];
}
