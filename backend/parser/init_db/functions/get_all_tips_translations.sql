DROP FUNCTION IF EXISTS public.get_all_tips_translations(_language_key text);

CREATE OR REPLACE FUNCTION public.get_all_tips_translations(_language_key text, _user_id integer)
  RETURNS json
  STABLE
  LANGUAGE SQL
AS
$$
WITH admin_lang_cte AS (
  SELECT lang_key
  FROM public.known_languages
  WHERE is_main_for_admins = TRUE
  LIMIT 1
)
SELECT COALESCE(json_agg(t.* ORDER BY t.id), '[]')
FROM (
       SELECT ti.*,
              li.id                                              AS species_id,
              li.image_url,
              li.title                                           AS title_by_latin,
              li.titles_by_languages,
              li.titles_by_languages ->> admin_lang_cte.lang_key AS title_by_admin,
              li.titles_by_languages ->> _language_key           AS title_by_language,
              r.titles_by_languages ->> admin_lang_cte.lang_key  AS rank_by_admin,
              r.titles_by_languages ->> _language_key            AS rank_by_language,
              (SELECT COALESCE(
                              JSONB_OBJECT_AGG(
                                      COALESCE(ch.lang_key, 'EntireTip'), JSONB_BUILD_OBJECT(
                                                                          'user_id', COALESCE(au.id, -1),
                                                                          'user_name', COALESCE(au.description, 'Super-Admin'),
                                                                          'last_modified', ch.last_modified
                                                                     )
                              ),
                              '{}'::jsonb
                      )
               FROM public.changed_tips ch
                        LEFT JOIN public.admin_users au ON au.id = ch.admin_user_id
               WHERE ch.tip_id = ti.id
                 AND NOT EXISTS (SELECT 1  -- ещё не прочитан этим пользователем
                                 FROM JSONB_ARRAY_ELEMENTS(ch.read_by_user_ids) item(value)
                                 WHERE item.value::int IS NOT DISTINCT FROM _user_id)
              ) AS modified_by_users
       FROM public.tips_of_the_day ti
              LEFT JOIN PUBLIC.list li ON ti.list_id = li.id
              LEFT JOIN public.ranks r ON li.type = r.type
              LEFT JOIN admin_lang_cte ON TRUE
     ) t
$$;
/*
SELECT *
FROM public.get_all_tips_translations('ru', null /*Super-Admin*/);

SELECT *
FROM public.get_all_tips_translations('ru', 1);
*/