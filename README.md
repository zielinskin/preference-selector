# preference-selector

To use the api directly, go to http://localhost:8080/api

To start the web application via gradle/bootRun run the following command:
gradlew bootRun

## Spring for GraphQL

The `preferences-graphql` module runs inside the existing application. Start it
with `gradlew :application:bootRun`, then send a query from PowerShell.

```powershell
Invoke-RestMethod -Uri http://localhost:8080/graphql -Method Post `
    -ContentType 'application/json' `
    -Body '{"query":"{ greeting }"}' | ConvertTo-Json
```

The schema is in `preferences-graphql/src/main/resources/graphql/preferences`.
REST and GraphQL share the JPA entities in `preferences-data` and the application's
datasource. After creating an option, replace `1` with its ID and try
`{ option(id: 1) { name optionType { name } } }`. The query selects both names.
Removing `optionType { name }` removes the join from the SQL query.
