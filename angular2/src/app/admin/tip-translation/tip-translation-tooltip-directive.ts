import {Directive, ElementRef, inject, Input, Renderer2} from '@angular/core';
import {TooltipDirective} from '../../common/tooltip-directive';
import {TipForTranslation} from '../models/tip-for-translation';
import {LanguageListItem} from '../../models/language-list-item';
import {TipTranslationLogicHelper} from './tip-translation-logic-helper';
import {RootDataKeeperService} from '../../common/root-data-keeper.service';

@Directive({
  selector: '[app-tip-translation-tooltip]'
})
export class TipTranslationTooltipDirective extends TooltipDirective {
  @Input('app-tip-translation-tooltip-tip')
  tip: TipForTranslation | null = null;
  @Input('app-tip-translation-tooltip-lang')
  lang: LanguageListItem | null = null;

  private _rootData = inject(RootDataKeeperService);
  private _logicHelper = inject(TipTranslationLogicHelper);

  constructor(el: ElementRef, renderer: Renderer2) {
    super(el, renderer);
  }

  protected override createInnerContent() {
    if (!this.tip || !this.lang)
      return null;

    const containerEl = this.renderer.createElement("div");
    const tableEl = this.renderer.createElement("table");
    {
      const langRow = this._createLangRow();
      this.renderer.appendChild(tableEl, langRow);

      const stateRow = this._createStateRow();
      this.renderer.appendChild(tableEl, stateRow);

      if (!this._rootData.canTranslateTipToLanguage(this.lang.lang_key)) {
        const permissionRow = this._createPermissionRow();
        this.renderer.appendChild(tableEl, permissionRow);
      }

      if (this.lang.lang_key in this.tip.modified_by_users) {
        const modificationRow = this._createModificationRow();
        this.renderer.appendChild(tableEl, modificationRow);
      }

    }
    this.renderer.appendChild(containerEl, tableEl);

    const shortContentEl = this._createShortContentEl();
    this.renderer.appendChild(containerEl, shortContentEl);

    return containerEl;
  }

  private _createLangRow() {
    const row = this.renderer.createElement("tr");
    {
      const sign = this.renderer.createElement("td");
      this.renderer.addClass(sign, "fit-content");
      {
        const textEl = this.renderer.createText(this.lang!.lang_key);
        this.renderer.appendChild(sign, textEl)
      }
      this.renderer.appendChild(row, sign);

      const description = this.renderer.createElement("td");
      this.renderer.addClass(description, "fill-container");
      this.renderer.setStyle(description, "text-align", "left");
      {
        const textEl = this.renderer.createText(this.lang!.comment);
        this.renderer.appendChild(description, textEl)
      }
      this.renderer.appendChild(row, description);
    }
    return row;
  }

  private _createStateRow() {
    const row = this.renderer.createElement("tr");
    {
      const sign = this.renderer.createElement("td");
      this.renderer.addClass(sign, "fit-content");
      const signSpan = this.renderer.createElement("span");
      const color = this._logicHelper.getColorForLanguage(this.tip!, this.lang!.lang_key);
      this.renderer.setStyle(signSpan, "background", color);
      this.renderer.addClass(signSpan, "text-img");
      {
        const value = !!this.tip!.tip_on_languages[this.lang!.lang_key] ? "V" : "X";
        const textEl = this.renderer.createText(value);
        this.renderer.appendChild(signSpan, textEl);
      }
      this.renderer.appendChild(sign, signSpan);
      this.renderer.appendChild(row, sign);

      const description = this.renderer.createElement("td");
      this.renderer.addClass(description, "fill-container");
      this.renderer.setStyle(description, "text-align", "left");
      {
        const value = !!this.tip!.tip_on_languages[this.lang!.lang_key]
          ? "Filled"
          : "Unfilled";
        const textEl = this.renderer.createText(value);
        this.renderer.appendChild(description, textEl);
      }
      this.renderer.appendChild(row, description);
    }
    return row;
  }

  private _createPermissionRow() {
    const row = this.renderer.createElement("tr");
    {
      const sign = this.renderer.createElement("td");
      this.renderer.addClass(sign, "fit-content");
      const signSpan = this.renderer.createElement("span");
      this.renderer.setStyle(signSpan, "background", "gray");
      this.renderer.addClass(signSpan, "text-img");
      {
        const textEl = this.renderer.createText("[ ]");
        this.renderer.appendChild(signSpan, textEl);
      }
      this.renderer.appendChild(sign, signSpan);
      this.renderer.appendChild(row, sign);

      const description = this.renderer.createElement("td");
      this.renderer.addClass(description, "fill-container");
      this.renderer.setStyle(description, "text-align", "left");
      {
        const textEl = this.renderer.createText("You can't translate to this language");
        this.renderer.appendChild(description, textEl);
      }
      this.renderer.appendChild(row, description);
    }
    return row;
  }

  private _createModificationRow() {
    const row = this.renderer.createElement("tr");
    {
      const modificationInfo = this.tip!.modified_by_users[this.lang!.lang_key];

      const sign = this.renderer.createElement("td");
      this.renderer.addClass(sign, "fit-content");
      const signSpan = this.renderer.createElement("span");
      const color = this._logicHelper.getColorForLanguageAuthor(this.tip!, this.lang!.lang_key);
      this.renderer.setStyle(signSpan, "background", color);
      this.renderer.addClass(signSpan, "text-img");
      {
        const value = modificationInfo.user_name.substring(0, 1);
        const textEl = this.renderer.createText(value);
        this.renderer.appendChild(signSpan, textEl);
      }
      this.renderer.appendChild(sign, signSpan);
      this.renderer.appendChild(row, sign);

      const description = this.renderer.createElement("td");
      this.renderer.addClass(description, "fill-container");
      this.renderer.setStyle(description, "text-align", "left");
      {
        const value = modificationInfo.user_name + " at " + modificationInfo.last_modified;
        const textEl = this.renderer.createText(value);
        this.renderer.appendChild(description, textEl);
      }
      this.renderer.appendChild(row, description);
    }
    return row;
  }

  private _createShortContentEl() {
    const shortContentEl = this.renderer.createElement("div")
    this.renderer.setStyle(shortContentEl, "text-align", "left");
    this.renderer.setStyle(shortContentEl, "max-width", "20rem");
    {
      const value = this._logicHelper.getShortTipTranslatedText(this.tip!, this.lang!.lang_key);
      const textEl = this.renderer.createText(value);
      this.renderer.appendChild(shortContentEl, textEl)
    }
    return shortContentEl;
  }
}
