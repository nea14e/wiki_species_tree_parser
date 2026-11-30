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
import {HashColorService} from '../../common/hash-color.service';

@Component({
  selector: 'app-tip-translation',
  imports: [
    ProdDbWarningComponent,
    NgClass
  ],
  templateUrl: './tip-translation.component.html',
  styleUrl: './tip-translation.component.css',
})
export class TipTranslationComponent implements OnInit, OnDestroy {

  readonly SHORT_TIP_TEXT_LENGTH = 160;

  isTestDb = signal(false);
  tips = signal<TipForTranslation[]>([]);
  isLoading = signal(false);

  rootData = inject(RootDataKeeperService);
  private _networkService = inject(NetworkTipTranslationService);
  private _changeDetectorRef = inject(ChangeDetectorRef);
  private _activatedRoute = inject(ActivatedRoute);
  private _activatedRouteSubscription: Subscription | null = null;
  private _router = inject(Router);
  private _toastService = inject(ToastrService);
  private _dialog = inject(MatDialog);
  private _hashColorService = inject(HashColorService);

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
        },
        error: error => {
          this._toastService.error(error);
          this.isLoading.set(false);
        }
      });
  }

  onShowInTreeClick(tip: TipForTranslation) {
    this._router.navigate(
      ['tree'],
      {
        queryParams: {id: tip.species_id}
      }
    );
  }

  getShortTipText(tip: TipForTranslation) {
    const langKey = this.rootData.selectedLanguageKey1();
    const text = tip.tip_on_languages[langKey];
    if (!!text) {
      return text!.substring(0, this.SHORT_TIP_TEXT_LENGTH) +
        (text.length > this.SHORT_TIP_TEXT_LENGTH ? "..." : "");
    }
    return "-";
  }

  getShortTipTranslatedText(tip: TipForTranslation, lang: LanguageListItem) {
    const text = tip.tip_on_languages[lang.lang_key];
    if (!!text) {
      return text!.substring(0, this.SHORT_TIP_TEXT_LENGTH) +
        (text.length > this.SHORT_TIP_TEXT_LENGTH ? "..." : "");
    }
    return "-";
  }

  getLanguageFillingStatus(tip: TipForTranslation, lang: LanguageListItem) {
    let result;
    if (lang.lang_key in tip.tip_on_languages && !!tip.tip_on_languages[lang.lang_key]) {
      result = "V";
    } else {
      result = "X";
    }

    if (!this.rootData.canTranslateTipToLanguage(lang.lang_key)) {
      result = "[" + result + "]";
    }

    return result;
  }

  onTipTranslationClick(tip: TipForTranslation, lang: LanguageListItem) {
    const matDialogRef = this._dialog.open(EditTipTranslationComponent, {
      panelClass: 'customized-panel-dialog'
    });
    matDialogRef.componentInstance.setCallerData(tip, lang.lang_key, (savedTip) => {
      tip.tip_on_languages = savedTip.tip_on_languages;
      this._changeDetectorRef.markForCheck();
    });
  }

  getColorForTipCell(tip: TipForTranslation, lang: LanguageListItem) {
    if (!this.rootData.canTranslateTipToLanguage(lang.lang_key)) {
      if (!!tip.tip_on_languages[lang.lang_key]) {
        return '#9eb89e';
      } else {
        return '#d2afaf';
      }
    }

    if (!!tip.tip_on_languages[lang.lang_key]) {
      return '#a6dca6';
    } else {
      return '#f57c7c';
    }
  }

  getBorderForTipCell(tip: TipForTranslation, lang: LanguageListItem) {
    if (!(lang.lang_key in tip.modified_by_users)) {
      return this.getColorForTipCell(tip, lang);
    }

    const tipModificationInfo = tip.modified_by_users[lang.lang_key];
    const color = this._hashColorService.stringToColor(tipModificationInfo.user_name);
    console.log('string:', tipModificationInfo.user_name, 'color:', color);
    return color;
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
      tip_on_languages: {}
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
}
