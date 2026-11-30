import {TipForTranslation} from '../models/tip-for-translation';
import {LanguageListItem} from '../../models/language-list-item';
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

    if (!this._rootData.canTranslateTipToLanguage(lang.lang_key)) {
      result = "[" + result + "]";
    }

    return result;
  }

  getColorForLanguage(tip: TipForTranslation, lang: LanguageListItem) {
    if (!this._rootData.canTranslateTipToLanguage(lang.lang_key)) {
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

  getColorForLanguageAuthor(tip: TipForTranslation, lang: LanguageListItem) {
    if (!(lang.lang_key in tip.modified_by_users)) {
      return this.getColorForLanguage(tip, lang);
    }

    const tipModificationInfo = tip.modified_by_users[lang.lang_key];
    return this._hashColorService.stringToColor(tipModificationInfo.user_name);
  }
}
