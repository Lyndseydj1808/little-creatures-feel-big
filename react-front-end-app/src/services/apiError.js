// Turns a failed response into an Error the pages can use:
//   status  = the HTTP code (409 = email taken, 429 = too many tries, ...)
//   message = the server's own validation messages if it sent any, otherwise the fallback
export async function createApiError(response, fallbackMessage) {
  let fieldErrors = {};
  try {
    const body = await response.json();
    fieldErrors = body.fieldErrors ?? {};
  } catch {
    // the server sent no JSON, so the fallback message is used
  }

  const messages = Object.values(fieldErrors);
  const error = new Error(
    messages.length > 0 ? `⚠️ ${messages.join(". ")}.` : fallbackMessage,
  );
  error.status = response.status;
  error.hasFieldErrors = messages.length > 0;
  return error;
}
