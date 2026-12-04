"""CSC 20 — Flask JSON microservice for adding two numbers.

GET  /       -> Server status
GET  /test   -> API health check
GET  /add    -> Add URL query parameters num1 and num2
POST /add    -> Add num1 and num2 supplied in a JSON body
"""

import math

from flask import Flask, jsonify, request

# Create an instance of the Flask application.
app = Flask(__name__)


@app.route('/', methods=['GET'])
def home():
    """Return a plain-text message confirming the server is running."""
    return 'Flask Microservice is Running Successfully!'


@app.route('/test', methods=['GET'])
def test():
    """Provide a simple API health-check endpoint."""
    return 'API Test Successful! Flask is Ready.'


@app.route('/add', methods=['GET', 'POST'])
def add_numbers():
    """Add two numbers from GET query parameters or POST JSON data."""
    try:
        if request.method == 'GET':
            # GET example: /add?num1=10&num2=20
            # URL query parameters arrive as strings, so convert to float.
            num1 = float(request.args.get('num1'))
            num2 = float(request.args.get('num2'))

        else:  # request.method == 'POST'
            # POST example: {"num1": 10, "num2": 20}
            # silent=True lets us respond with our own JSON error for invalid JSON.
            data = request.get_json(silent=True)
            if not isinstance(data, dict):
                raise ValueError('Expected a JSON object.')
            num1 = float(data['num1'])
            num2 = float(data['num2'])

        # Reject NaN and infinite numbers, which aren't standard JSON numbers.
        if not (math.isfinite(num1) and math.isfinite(num2)):
            raise ValueError('Numbers must be finite.')

        result = num1 + num2
        if not math.isfinite(result):
            raise ValueError('Result is not finite.')

        # Flask converts this dictionary into a JSON HTTP response.
        return jsonify({'num1': num1, 'num2': num2, 'result': result})

    except (TypeError, ValueError, KeyError, OverflowError):
        # Missing inputs, invalid numbers, or malformed JSON.
        return jsonify({'error': 'Please provide valid num1 and num2.'}), 400
    except Exception:
        # Keep details of unexpected server errors out of the public response.
        app.logger.exception('Unexpected error while adding numbers')
        return jsonify({'error': 'An unexpected error occurred.'}), 500


if __name__ == '__main__':
    # Local development server; accessible from this computer only.
    # Do not use Flask debug mode for a publicly exposed server.
    app.run(host='127.0.0.1', port=5000, debug=True)
