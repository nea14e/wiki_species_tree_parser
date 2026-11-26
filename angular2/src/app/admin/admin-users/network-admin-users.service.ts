import {Injectable} from '@angular/core';
import {Observable} from 'rxjs';
import {BaseNetworkAdminService} from '../network-admin.service';
import {environment} from '../../../environments/environment';
import {AdminResponse} from '../models/admin-response';
import {AdminUser} from '../models/admin-user';
import {AdminList} from '../models/admin-list';

@Injectable({
  providedIn: 'root'
})
export class NetworkAdminUsersService extends BaseNetworkAdminService {

  public getAdminUsers(adminKey: string): Observable<AdminList<AdminUser>> {
    // Запрос возвращает либо AdminUsersList, либо AdminResponse.
    // Но во втором случае мы превращаем данные в ошибку, поэтому AdminResponse в ответ никогда не выдаётся.
    return this.pipeAdminQueries(
      this.http.post<AdminList<AdminUser> | AdminResponse>(environment.BACKEND_API_URL + 'admin_get_admin_users', {adminKey})
    );
  }

  public createAdminUser(user: AdminUser, adminKey: string): Observable<AdminResponse> {
    return this.pipeAdminQueries(
      this.http.post<AdminResponse>(environment.BACKEND_API_URL + 'admin_add_admin_user', {adminKey, data: user})
    );
  }

  public saveAdminUser(user: AdminUser, adminKey: string): Observable<AdminResponse> {
    return this.pipeAdminQueries(
      this.http.post<AdminResponse>(environment.BACKEND_API_URL + 'admin_edit_admin_user', {adminKey, data: user})
    );
  }

  public deleteAdminUser(id: number, adminKey: string): Observable<AdminResponse> {
    return this.pipeAdminQueries(
      this.http.post<AdminResponse>(environment.BACKEND_API_URL + 'admin_delete_admin_user', {adminKey, id})
    );
  }

}
