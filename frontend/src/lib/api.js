// All talking to the backend goes through these two functions.
//
// fetch() sends a request to the backend. The answer takes a moment to arrive,
// so we write "await" to wait for it. A function that uses await must be "async".

/** Ask the backend for data.  Example: const properties = await getData('/api/properties') */
export async function getData(url) {
  const response = await fetch(url)
  return readAnswer(response)
}

/**
 * Send data to the backend.
 * Example: const property = await sendData('POST', '/api/properties', { propertyCode: 'A5', propertyType: 'APARTMENT' })
 */
export async function sendData(method, url, data) {
  const response = await fetch(url, {
    method: method, // 'POST' to add something new, 'PUT' to change something
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(data), // turn the JS object into JSON text
  })
  return readAnswer(response)
}

// Turns the JSON text from the backend back into a JS object.
// If the backend said "error" (status 400, 401, 404...), we throw its message
// so the page can catch it and show it.
async function readAnswer(response) {
  const text = await response.text()

  let data = null
  if (text !== '') {
    data = JSON.parse(text)
  }

  if (!response.ok) {
    let message = 'Something went wrong. Is the backend running?'
    if (data !== null && data.detail) {
      message = data.detail // the backend's own message, e.g. "Wrong username or password"
    }
    throw new Error(message)
  }

  return data
}
