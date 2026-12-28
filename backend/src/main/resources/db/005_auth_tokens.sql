```sql
/*
===============================================================================
 Database:       DynamoDB
 Table:          FLUXBANK_auth_tokens
 Environment:    LocalStack / AWS DynamoDB
 Billing Mode:   PAY_PER_REQUEST
===============================================================================

 NOTE:
 DynamoDB does not support native SQL DDL statements such as CREATE TABLE.
 This file documents the table definition and provides the AWS CLI command
 required to create it.

-------------------------------------------------------------------------------
 PRIMARY KEY
-------------------------------------------------------------------------------

 Attribute: jwt_token
 Type:      String (S)
 Key Type:  HASH (Partition Key)

-------------------------------------------------------------------------------
 GLOBAL SECONDARY INDEX (GSI)
-------------------------------------------------------------------------------

 Index Name: client_id-expires_at-index

 Partition Key:
   client_id   String (S)

 Sort Key:
   expires_at  String (S)

 Projection:
   ALL

-------------------------------------------------------------------------------
 ATTRIBUTES
-------------------------------------------------------------------------------

 jwt_token   String   Primary Key
 id          String
 client_id   String
 expires_at  String
 created_at  String
 updated_at  String

-------------------------------------------------------------------------------
 AWS CLI - TABLE CREATION (LocalStack)
-------------------------------------------------------------------------------

 aws --endpoint-url=http://localhost:4566 dynamodb create-table \
   --table-name FLUXBANK_auth_tokens \
   --attribute-definitions \
     AttributeName=jwt_token,AttributeType=S \
     AttributeName=client_id,AttributeType=S \
     AttributeName=expires_at,AttributeType=S \
   --key-schema \
     AttributeName=jwt_token,KeyType=HASH \
   --global-secondary-indexes '[{"IndexName":"client_id-expires_at-index","KeySchema":[{"AttributeName":"client_id","KeyType":"HASH"},{"AttributeName":"expires_at","KeyType":"RANGE"}],"Projection":{"ProjectionType":"ALL"}}]' \
   --billing-mode PAY_PER_REQUEST

===============================================================================
*/
```
