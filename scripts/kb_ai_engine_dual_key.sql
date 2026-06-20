-- AI engine: split Chat App API Key and Dataset Service API Key
SET NAMES utf8mb4;

ALTER TABLE kb_dify_config
  ADD COLUMN dataset_api_key varchar(500) DEFAULT '' COMMENT 'Dataset Service API Key' AFTER api_key;

UPDATE kb_dify_config
SET dataset_api_key = api_key
WHERE (dataset_api_key IS NULL OR dataset_api_key = '') AND api_key IS NOT NULL AND api_key != '';
