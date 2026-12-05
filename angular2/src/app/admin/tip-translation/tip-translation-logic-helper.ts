import {TipForTranslation} from '../models/tip-for-translation';
import {inject, Service} from '@angular/core';
import {RootDataKeeperService} from '../../common/root-data-keeper.service';
import {HashColorService} from '../../common/hash-color.service';

@Service()
export class TipTranslationLogicHelper {

  readonly SHORT_TIP_TEXT_LENGTH = 160;

  private _rootData = inject(RootDataKeeperService);
  private _hashColorService = inject(HashColorService);

  getShortTipText(tip: TipForTranslation) {
    const langKey = this._rootData.selectedLanguageKey1();
    return this.getShortTipTranslatedText(tip, langKey);
  }

  getShortTipTranslatedText(tip: TipForTranslation, langKey: string) {
    const text = tip.tip_on_languages[langKey];
    if (!!text) {
      return text!.substring(0, this.SHORT_TIP_TEXT_LENGTH) +
        (text.length > this.SHORT_TIP_TEXT_LENGTH ? "..." : "");
    }
    return "-";
  }

  getLanguageFillingStatus(tip: TipForTranslation, langKey: string) {
    let result;
    if (langKey in tip.tip_on_languages && !!tip.tip_on_languages[langKey]) {
      result = "V";
    } else {
      result = "X";
    }

    if (!this._rootData.canTranslateTipToLanguage(langKey)) {
      result = "[" + result + "]";
    }

    return result;
  }

  getColorForLanguage(tip: TipForTranslation, langKey: string) {
    if (!this._rootData.canTranslateTipToLanguage(langKey)) {
      if (!!tip.tip_on_languages[langKey]) {
        return '#9eb89e';
      } else {
        return '#d2afaf';
      }
    }

    if (!!tip.tip_on_languages[langKey]) {
      return '#a6dca6';
    } else {
      return '#f57c7c';
    }
  }

  getColorForLanguageAuthor(tip: TipForTranslation, langKey: string) {
    if (!(langKey in tip.modified_by_users)) {
      return this.getColorForLanguage(tip, langKey);
    }

    const tipModificationInfo = tip.modified_by_users[langKey];
    return this._hashColorService.stringToColor(tipModificationInfo.user_name);
  }

  getColorForEntireTip(tip: TipForTranslation) {
    if (!this._rootData.canManageTips()) {
      if (tip.is_deleted === false) {
        return '#9eb89e';
      } else {
        return '#bcbbbb';
      }
    }

    if (tip.is_deleted === false) {
      return '#a6dca6';
    } else {
      return '#737272';
    }
  }

  getColorForEntireTipAuthor(tip: TipForTranslation) {
    if (!('EntireTip' in tip.modified_by_users)) {
      return this.getColorForEntireTip(tip);
    }

    const tipModificationInfo = tip.modified_by_users['EntireTip'];
    return this._hashColorService.stringToColor(tipModificationInfo.user_name);
  }
}
