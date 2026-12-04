"""Run with: python -m unittest -v"""

import unittest

from app import app


class FlaskAdditionTests(unittest.TestCase):
    def setUp(self):
        app.config['TESTING'] = True
        self.client = app.test_client()

    def test_home(self):
        response = self.client.get('/')
        self.assertEqual(response.status_code, 200)
        self.assertEqual(response.get_data(as_text=True),
                         'Flask Microservice is Running Successfully!')

    def test_health_check(self):
        response = self.client.get('/test')
        self.assertEqual(response.status_code, 200)
        self.assertEqual(response.get_data(as_text=True),
                         'API Test Successful! Flask is Ready.')

    def test_add_get(self):
        response = self.client.get('/add?num1=10&num2=20')
        self.assertEqual(response.status_code, 200)
        self.assertEqual(response.get_json(),
                         {'num1': 10.0, 'num2': 20.0, 'result': 30.0})

    def test_add_post(self):
        response = self.client.post('/add', json={'num1': 10, 'num2': 20})
        self.assertEqual(response.status_code, 200)
        self.assertEqual(response.get_json(),
                         {'num1': 10.0, 'num2': 20.0, 'result': 30.0})

    def test_missing_get_parameter(self):
        response = self.client.get('/add?num1=10')
        self.assertEqual(response.status_code, 400)
        self.assertIn('error', response.get_json())

    def test_invalid_post_json(self):
        response = self.client.post('/add', data='not json',
                                    content_type='application/json')
        self.assertEqual(response.status_code, 400)
        self.assertIn('error', response.get_json())

    def test_bad_post_number(self):
        response = self.client.post('/add', json={'num1': 'abc', 'num2': 20})
        self.assertEqual(response.status_code, 400)

    def test_negative_numbers(self):
        response = self.client.get('/add?num1=-4.5&num2=2')
        self.assertEqual(response.status_code, 200)
        self.assertAlmostEqual(response.get_json()['result'], -2.5)

    def test_non_finite_number(self):
        response = self.client.get('/add?num1=NaN&num2=10')
        self.assertEqual(response.status_code, 400)


if __name__ == '__main__':
    unittest.main()
