CREATE OR REPLACE FUNCTION public.get_tree_siblings(
    _id bigint,
    _parent_mode parent_mode,
    _language_key1 text,
    _language_key2 text DEFAULT NULL::text
)
    RETURNS json
AS
$$
DECLARE
    _cur_parent_id    bigint;
    _cur_parent_title text;
    _cur_level_type   text;
    _result           json;
BEGIN
    SELECT CASE _parent_mode
               WHEN 'regular' THEN regular_ranks_only_parent_id
               WHEN 'named_only' THEN named_ranks_only_parent_id
               WHEN 'all' THEN parent_id
               END AS parent_id,
           CASE _parent_mode
               WHEN 'regular' THEN regular_ranks_only_parent_title
               WHEN 'named_only' THEN named_ranks_only_parent_title
               WHEN 'all' THEN parent_title
               END AS parent_title,
           "type"
    INTO _cur_parent_id, _cur_parent_title, _cur_level_type
    FROM public.list
    WHERE id = _id;

    RAISE NOTICE 'CURRENT PARENT: _cur_parent_id = ''%'', _cur_level_type = ''%'', _cur_parent_title = ''%''.',
        _cur_parent_id, _cur_level_type, _cur_parent_title;

    SELECT JSON_AGG(t ORDER BY title_for_language1)
    INTO _result
    FROM (SELECT id,
                 CASE
                     WHEN _language_key1 != 'latin' THEN titles_by_languages ->> _language_key1
                     ELSE latin
                     END AS title_for_language1,
                 CASE
                     WHEN _language_key2 = 'latin' THEN latin
                     WHEN _language_key2 IS NOT NULL THEN titles_by_languages ->> _language_key2
                     WHEN _language_key2 IS NULL THEN NULL
                     END AS title_for_language2,
                 latin   AS title_latin,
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
                 FALSE   AS is_expanded,
                 FALSE   AS is_selected
          FROM public.list
          WHERE (CASE _parent_mode
                     WHEN 'regular' THEN regular_ranks_only_parent_id
                     WHEN 'named_only' THEN named_ranks_only_parent_id
                     WHEN 'all' THEN parent_id
              END) IS NOT DISTINCT FROM _cur_parent_id -- Элементы, дочерние к текущему родителю (к NULL для корня дерева)
            AND "type" = _cur_level_type               -- Текущий родитель может иметь дочерние на нескольких уровнях. Тогда подгружаем только уровень с прошлым родителем
            AND id != _id
            AND is_deleted = FALSE) t;

    IF _result IS NULL THEN
        _result = '[]';
    END IF;
    
    RETURN _result;
END;
$$
    LANGUAGE plpgsql;