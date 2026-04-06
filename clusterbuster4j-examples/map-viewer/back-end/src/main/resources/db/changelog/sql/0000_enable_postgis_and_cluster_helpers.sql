CREATE EXTENSION IF NOT EXISTS postgis;

CREATE OR REPLACE FUNCTION FIRST_AGG(anyelement, anyelement)
    RETURNS anyelement
    LANGUAGE SQL IMMUTABLE STRICT AS 'SELECT $1;';

DROP AGGREGATE IF EXISTS FIRST(anyelement);

CREATE AGGREGATE FIRST(sfunc = FIRST_AGG, basetype = anyelement, stype = anyelement);
