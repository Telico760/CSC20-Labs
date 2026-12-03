"""Run with: python3 -m unittest test_core.py"""
import unittest
from unittest.mock import patch
from app import addition_response, number_words, parse_int

class TestAddition(unittest.TestCase):
    def test_words(self):
        self.assertEqual(number_words(1250), 'one thousand two hundred fifty')
        self.assertEqual(number_words(-3), 'minus three')
        self.assertEqual(number_words(0), 'zero')
        self.assertEqual(number_words(2_000_000), 'two million')

    def test_input(self):
        self.assertEqual(parse_int('25'), 25)
        for invalid in ['1.5', 'hello', None, True, '1000000000']:
            with self.assertRaises(ValueError):
                parse_int(invalid)

    def test_fallback(self):
        answer, status = addition_response({'firstNumber': 1000, 'secondNumber': 250,
                                             'language': 'en'})
        self.assertEqual(status, 200)
        self.assertEqual(answer['resultWords'], 'one thousand two hundred fifty')
        self.assertEqual(answer['sum'], 1250)

    @patch('app.api_key', return_value='')
    def test_non_english_needs_gemini(self, _mock):
        answer, status = addition_response({'firstNumber': 10, 'secondNumber': 20, 'language': 'es'})
        self.assertEqual(status, 200)
        self.assertEqual(answer['provider'], 'local')
        self.assertTrue(answer['warning'])

if __name__ == '__main__':
    unittest.main()
