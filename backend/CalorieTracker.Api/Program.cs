// Responsable : Sassi Soundous
using CalorieTracker.Api.Data;
using Microsoft.AspNetCore.Diagnostics;
using Microsoft.Data.SqlClient;
using Microsoft.EntityFrameworkCore;

var builder = WebApplication.CreateBuilder(args);

// Connexion à SQL Server (chaîne de connexion dans appsettings.json)
builder.Services.AddDbContext<AppDbContext>(options =>
    options.UseSqlServer(builder.Configuration.GetConnectionString("CalorieTracker")));

builder.Services.AddControllers();
builder.Services.AddProblemDetails();   // erreurs au format JSON standard
builder.Services.AddSwaggerGen(options =>
    options.IncludeXmlComments(Path.Combine(AppContext.BaseDirectory, "CalorieTracker.Api.xml")));

var app = builder.Build();

// Erreurs imprévues : 503 si SQL Server ne répond pas, sinon 500
app.UseExceptionHandler(errorApp => errorApp.Run(async context =>
{
    Exception? error = context.Features.Get<IExceptionHandlerFeature>()?.Error;
    bool databaseError = error?.GetBaseException() is SqlException || error is SqlException;
    await Results.Problem(
        statusCode: databaseError ? 503 : 500,
        title: databaseError ? "La base de données est inaccessible." : "Erreur interne du serveur."
    ).ExecuteAsync(context);
}));
app.UseStatusCodePages();

// Page de test : http://localhost:5080/swagger
app.UseSwagger();
app.UseSwaggerUI();

app.MapControllers();
app.Run();
