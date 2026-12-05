import {ChangeDetectorRef, Component, inject, OnDestroy, OnInit, signal} from '@angular/core';
import {NetworkTipTranslationService} from './network-tip-translation.service';
import {RootDataKeeperService} from '../../common/root-data-keeper.service';
import {TipForTranslation} from '../models/tip-for-translation';
import {ActivatedRoute, Router} from '@angular/router';
import {LanguageListItem} from '../../models/language-list-item';
import {MatDialog} from '@angular/material/dialog';
import {EditTipTranslationComponent} from './edit-tip-translation/edit-tip-translation.component';
import {Subscription} from 'rxjs';
import {ToastrService} from 'ngx-toastr';
import {ProdDbWarningComponent} from '../prod-db-warning/prod-db-warning.component';
import {NgClass} from '@angular/common';
import {TipTranslationLogicHelper} from './tip-translation-logic-helper';
import {TipTranslationTooltipDirective} from './tip-translation-tooltip-directive';
import {TipModificationInfo} from '../models/tip-modification-info';
import {AdminUserInfo} from '../models/admin-user-info';
import {HashColorService} from '../../common/hash-color.service';

@Component({
  selector: 'app-tip-translation',
  imports: [
    ProdDbWarningComponent,
    NgClass,
    TipTranslationTooltipDirective
  ],
  templateUrl: './tip-translation.component.html',
  styleUrl: './tip-translation.component.css',
})
export class TipTranslationComponent implements OnInit, OnDestroy {


  isTestDb = signal(false);
  userInfos = signal<AdminUserInfo[]>([]);
  tips = signal<TipForTranslation[]>([]);
  isLoading = signal(false);

  rootData = inject(RootDataKeeperService);
  logicHelper = inject(TipTranslationLogicHelper);
  private _hashColorService = inject(HashColorService);
  private _networkService = inject(NetworkTipTranslationService);
  private _changeDetectorRef = inject(ChangeDetectorRef);
  private _activatedRoute = inject(ActivatedRoute);
  private _activatedRouteSubscription: Subscription | null = null;
  private _router = inject(Router);
  private _toastService = inject(ToastrService);
  private _dialog = inject(MatDialog);

  ngOnInit() {
    this.reload();

    this._activatedRouteSubscription = this._activatedRoute.queryParamMap
      .subscribe(paramMap => {
        if (paramMap.has("attachToTipId") && paramMap.has("attachItemId")) {
          const attachToTipId = +paramMap.get("attachToTipId")!;
          const speciesId = +paramMap.get("attachItemId")!;
          const adminKey = this.rootData.adminPassword;
          if (!adminKey) {
            return;
          }
          this._networkService.attachTipToTree(attachToTipId, speciesId, adminKey)
            .subscribe({
              next: (result) => {
                this._toastService.success(result.message);
                this.reload();
              },
              error: error => {
                this._toastService.error(error);
              }
            });
        }
      });
  }

  reload() {
    if (!this.rootData.adminPassword) {
      return;
    }

    this.isLoading.set(true);
    this._networkService.getTipsTranslations(this.rootData.adminPassword)
      .subscribe({
        next: result => {
          this.isTestDb.set(result.is_test_db);
          this.tips.set(result.items);
          this.isLoading.set(false);
          this._updateUserInfos();
        },
        error: error => {
          this._toastService.error(error);
          this.isLoading.set(false);
        }
      });
  }

  private _updateUserInfos() {
    const userNamesList = this.tips().flatMap(
      tip => Object.keys(tip.modified_by_users)
        .map(key => tip.modified_by_users[key].user_name)
    );
    const distinctUserNames = [...new Set(userNamesList)];
    const userInfos = distinctUserNames.map(userName => {
      return {
        description: userName,
        color: this._hashColorService.stringToColor(userName),
        count: this.tips().reduce(
          (sum, tip) => Object.keys(tip.modified_by_users)
            .filter(key => tip.modified_by_users[key].user_name === userName)
            .length + sum
          , 0
        )
      } as AdminUserInfo;
    })
      .sort((a, b) => a.description < b.description ? 1 : -1);
    this.userInfos.set(userInfos);
  }

  onShowInTreeClick(tip: TipForTranslation) {
    this._router.navigate(
      ['tree'],
      {
        queryParams: {id: tip.species_id}
      }
    );
  }

  onTipTranslationClick(tip: TipForTranslation, lang: LanguageListItem) {
    const matDialogRef = this._dialog.open(EditTipTranslationComponent, {
      panelClass: 'customized-panel-dialog'
    });
    matDialogRef.componentInstance.setCallerData(tip, lang.lang_key, (savedTip) => {
      tip.tip_on_languages = savedTip.tip_on_languages;

      const adminLoginInfo = this.rootData.adminLoginInfo();
      if (!!adminLoginInfo) {
        tip.modified_by_users[lang.lang_key] = {
          user_id: adminLoginInfo.user_id,
          user_name: adminLoginInfo.description,
          last_modified: (new Date()).toISOString()
        } as TipModificationInfo;
      }

      this._changeDetectorRef.markForCheck();
    });
  }

  onAttachToTreeClick(tip: TipForTranslation) {
    this._router.navigate(
      ['tree'],
      {
        queryParams: {attachToTipId: tip.id},
        queryParamsHandling: "merge"
      }
    );
  }

  onDetachFromTreeClick(tip: TipForTranslation) {
    if (!confirm(this.rootData.translationRoot()?.translations.detach_from_tree + "?")) {
      return;
    }
    const adminKey = this.rootData.adminPassword;
    if (!adminKey) {
      return;
    }
    this._networkService.detachTipFromTree(tip.id, adminKey)
      .subscribe({
        next: _ => {
          this.reload();
        },
        error: error => {
          this._toastService.error(error);
        }
      });
  }

  onCreateClick() {
    const matDialogRef = this._dialog.open(EditTipTranslationComponent, {
      panelClass: 'customized-panel-dialog'
    });
    const tip = {
      tip_on_languages: {},
      modified_by_users: {}
    } as TipForTranslation;
    const langKey = this.rootData.selectedLanguageKey1();
    matDialogRef.componentInstance.setCallerData(tip, langKey, (savedTip) => {
      tip.tip_on_languages = savedTip.tip_on_languages;
      this.reload();
    });
  }

  onDeleteClick(tip: TipForTranslation) {
    if (!this.rootData.adminPassword) {
      return;
    }
    if (!confirm(this.rootData.translationRoot()?.translations.delete + "?")) {
      return;
    }
    this._networkService.deleteTip(tip.id, this.rootData.adminPassword)
      .subscribe({
        next: _ => {
          this.reload();
        },
        error: error => {
          this._toastService.error(error);
        }
      })
  }

  ngOnDestroy() {
    this._activatedRouteSubscription?.unsubscribe();
  }

  onMarkChangesAsReadClick() {
    const message = this.rootData.translationRoot()?.translations.admin_mark_tip_changes_as_read;
    if (!confirm(message + "?")) {
      return;
    }

    const adminKey = this.rootData.adminPassword;
    if (!adminKey) {
      return;
    }

    this._networkService.markChangesAsRead(adminKey)
      .subscribe({
        next: _ => {
          this._toastService.success(message);
          this.reload();
        },
        error: error => {
          this._toastService.error(error);
        }
      })
  }
}
