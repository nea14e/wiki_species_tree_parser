DROP FUNCTION IF EXISTS public.get_tree_default(_language_key text);

DROP FUNCTION IF EXISTS public.get_tree_default(
    _language_key1 text,
    _language_key2 text
);

CREATE OR REPLACE FUNCTION public.get_tree_default(
    _parent_mode parent_mode,
    _language_key1 text, 
    _language_key2 text DEFAULT NULL::text
)
    RETURNS json
  STABLE
  LANGUAGE plpgsql
AS
$$
DECLARE
  _levels_json             jsonb = '[]'::jsonb;
  _level_object_json       jsonb = '{}'::jsonb;
  _level_items_json        jsonb = '[]'::jsonb;
  _cur_rank                record;
BEGIN
  -- When page is opened with default routing, show first 3 levels fully

  -- Cycle by _cur_level_type:
  FOR _cur_rank IN
    SELECT "type"                                                  AS "type",
           titles_by_languages ->> _language_key1 AS rank_for_language1,
           "type" AS rank_latin
    FROM public.ranks
    WHERE (is_regular AND _parent_mode = 'regular')
        OR _parent_mode = 'named_only'
        OR _parent_mode = 'all'
    ORDER BY "order" DESC -- we are going from top level to bottom
    LIMIT 3 -- show 3 highest levels
    LOOP

      -- RAISE NOTICE 'NEXT _cur_level_type: ''%''.', _cur_level_type;

      SELECT jsonb_agg(t ORDER BY title_for_language1) INTO _level_items_json
      FROM (
             SELECT id,
                    CASE
                        WHEN _language_key1 != 'latin' THEN titles_by_languages ->> _language_key1
                        ELSE latin
                    END AS title_for_language1,
                    CASE
                        WHEN _language_key2 = 'latin' THEN latin
                        WHEN _language_key2 IS NOT NULL THEN titles_by_languages ->> _language_key2
                        WHEN _language_key2 IS NULL THEN NULL
                    END AS title_for_language2,
                    latin AS title_latin,
                    page_id,
                    image_url,
                    CASE _parent_mode
                        WHEN 'regular' THEN regular_ranks_only_parent_id
                        WHEN 'named_only' THEN named_ranks_only_parent_id
                        WHEN 'all' THEN parent_id
                    END AS parent_id,
                    CASE _parent_mode
                        WHEN 'regular' THEN regular_ranks_only_leaves_count
                        WHEN 'named_only' THEN named_ranks_only_leaves_count
                        WHEN 'all' THEN leaves_count
                    END AS leaves_count,
                    FALSE                                                  AS is_expanded,
                    FALSE                                                  AS is_selected
             FROM public.list
             WHERE "type" = _cur_rank."type"
               AND is_deleted = FALSE
           ) t;

      -- RAISE NOTICE '_level_json: array: ''%''.', _level_json;
      -- RAISE NOTICE 'jsonb_array_length(_level_json): ''%''.', jsonb_array_length(_level_json);

      _level_object_json = jsonb_build_object(
          'type', _cur_rank."type",
          'rank_for_language1', _cur_rank.rank_for_language1,
          'rank_latin', _cur_rank.rank_latin,
          'items', _level_items_json,
          'level_parent_id', NULL,
          'level_parent_title', NULL,
          'is_level_has_selected_item', FALSE,
          'load_more_count', NULL
        );
      -- RAISE NOTICE '_level_json: object: ''%''.', _level_json;

      _levels_json = jsonb_insert(
          jsonb_in := _levels_json,
          path := '{-1}', -- put to the end of levels' list
          replacement := _level_object_json,
          insert_after := TRUE
        );

    END LOOP; -- Cycle by _cur_level_type:


  RETURN jsonb_build_object(
      '_id', NULL,
      '_parent_mode', _parent_mode,
      '_language_key1', _language_key1,
      '_language_key2', _language_key2,
      'levels', _levels_json
    )::json;
END;
$$;