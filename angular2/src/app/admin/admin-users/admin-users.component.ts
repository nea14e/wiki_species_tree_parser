import {Component, computed, inject, OnInit, signal} from '@angular/core';
import {AdminUser} from '../models/admin-user';
import {NetworkAdminUsersService} from './network-admin-users.service';
import {RootDataKeeperService} from '../../common/root-data-keeper.service';
import {ProdDbWarningComponent} from '../prod-db-warning/prod-db-warning.component';
import {ToastrService} from 'ngx-toastr';
import {FormsModule} from '@angular/forms';
import {RIGHTS} from '../models/right';
import {CopyToClipboardService} from '../../common/copy-to-clipboard.service';

@Component({
  selector: 'app-admin-users',
  imports: [
    ProdDbWarningComponent,
    FormsModule
  ],
  templateUrl: './admin-users.component.html',
  styleUrl: './admin-users.component.css',
})
export class AdminUsersComponent implements OnInit {

  adminUsers = signal<AdminUser[]>([]);
  editingUser = signal<AdminUser | null>(null);
  addedLanguages = computed(() => {
    const editingUser = this.editingUser();
    if (!editingUser) {
      return [];
    }
    return editingUser.rights_list
      .filter(right => [RIGHTS.EDIT_DB_TASKS, RIGHTS.EDIT_LANGUAGES_LIST, RIGHTS.EDIT_TIPS_LIST].includes(right) === false)
  })
  languageToAdd = signal<string>("en");
  languagesToAddList = computed(() => {
    const editingUser = this.editingUser();
    if (!editingUser) {
      return [];
    }
    return this.rootData.languagesList()
      .filter(language => editingUser.rights_list.includes(language.lang_key) === false)
  });
  isNew = computed(() => this.editingUser() && !this.editingUser()!.id);
  isTestDb = signal(false);

  rootData = inject(RootDataKeeperService);
  private _networkService = inject(NetworkAdminUsersService);
  private _toastService = inject(ToastrService);
  private _clipboardService = inject(CopyToClipboardService);

  ngOnInit() {
    this.reload();
  }

  reload() {
    const adminKey = this.rootData.adminPassword;
    if (!adminKey) {
      return;
    }
    this._networkService.getAdminUsers(adminKey)
      .subscribe({
        next: data => {
          this.adminUsers.set(data.items);
          this.isTestDb.set(data.is_test_db);
        },
        error: error => {
          this._toastService.error(error);
        }
      })
  }

  onCreateClick() {
    this.editingUser.set(new AdminUser());
  }

  onEditClick(user: AdminUser) {
    const userClone = JSON.parse(JSON.stringify(user));
    this.editingUser.set(userClone);
  }

  onDeleteClick(user: AdminUser) {
    if (!confirm(this.rootData.translationRoot()?.translations.delete + "?")) {
      return;
    }

    const adminKey = this.rootData.adminPassword;
    if (!adminKey) {
      return;
    }

    this._networkService.deleteAdminUser(user.id, adminKey)
      .subscribe({
        next: data => {
          this._toastService.success(data.message);
          this.reload();
          if (!!this.editingUser() && this.editingUser()!.id === user.id) {
            this.editingUser.set(null);
          }
        },
        error: error => {
          this._toastService.error(error);
        }
      });
  }

  onCancelEditingClick() {
    this.editingUser.set(null);
  }

  onSaveEditingClick() {
    const adminKey = this.rootData.adminPassword;
    if (!adminKey) {
      return;
    }

    const editingUser = this.editingUser();
    if (!editingUser) {
      return;
    }

    if (!editingUser.description) {
      this._toastService.error("description is required");
      return;
    }
    if (!editingUser.password) {
      this._toastService.error("password is required");
      return;
    }

    (
      this.isNew()
        ? this._networkService.createAdminUser(editingUser, adminKey)
        : this._networkService.saveAdminUser(editingUser, adminKey)
    )
      .subscribe({
        next: data => {
          this._toastService.success(data.message);
          this.editingUser.set(null);
          this.reload();
        },
        error: error => {
          this._toastService.error(error);
        }
      });
  }

  protected readonly RIGHTS = RIGHTS;

  onRightChanged(value: boolean, right: string) {
    const editingUser = this.editingUser();
    if (!editingUser) {
      return;
    }

    const rightIndex = editingUser.rights_list.indexOf(right);
    if (value === true) {
      if (rightIndex === -1) {
        editingUser.rights_list.push(right);
      }
    } else {
      if (rightIndex >= 0) {
        editingUser.rights_list.splice(rightIndex, 1);
      }
    }
  }

  onAddLanguageRightClick() {
    const editingUser = this.editingUser();
    if (!editingUser) {
      return;
    }

    const langKey = this.languageToAdd();
    if (!editingUser.rights_list.includes(langKey)) {
      editingUser.rights_list.push(langKey);
    }

    const copyToTriggerSignal = JSON.parse(JSON.stringify(editingUser));
    this.editingUser.set(copyToTriggerSignal);
  }

  getSelectedLanguageRight(langKey: string) {
    const languages = this.rootData.languagesList().filter(language => language.lang_key === langKey);
    if (!languages || languages.length === 0) {
      return langKey;
    }
    const language = languages[0];
    return langKey + " - " + language.comment;
  }

  onDeleteLanguageRightClick(langKey: string) {
    const editingUser = this.editingUser();
    if (!editingUser) {
      return;
    }

    const index = editingUser.rights_list.indexOf(langKey);
    if (index >= 0) {
      editingUser.rights_list.splice(index, 1);
    }

    const copyToTriggerSignal = JSON.parse(JSON.stringify(editingUser));
    this.editingUser.set(copyToTriggerSignal);
  }

  onCopyPasswordClick() {
    const editingUser = this.editingUser();
    if (!editingUser) {
      return;
    }
    this._clipboardService.copy(editingUser.password);
    this._toastService.success("Password copied");
  }
}
