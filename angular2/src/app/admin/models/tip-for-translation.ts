import {TranslationsByLanguages} from './translations-by-languages';
import {TipModificationDictionary} from './tip-modification-dictionary';

export interface TipForTranslation {
  id: number;
  tip_on_languages: TranslationsByLanguages;
  species_id: number | null;
  page_id: string;
  image_url: string;
  titles_by_languages: TranslationsByLanguages;
  wikipedias_by_languages: TranslationsByLanguages;
  title_by_latin: string;
  title_by_admin: string;
  title_by_language: string;
  rank_by_admin: string;
  rank_by_language: string;
  modified_by_users: TipModificationDictionary;
  is_deleted: boolean;
}
