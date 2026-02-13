#!/usr/bin/env python3
"""
AI Price Prediction Service
Flask REST API for crop price forecasting
"""

from flask import Flask, request, jsonify
from flask_cors import CORS
import numpy as np
from datetime import datetime, timedelta
import logging

# Configure logging
logging.basicConfig(level=logging.INFO)
logger = logging.getLogger(__name__)

app = Flask(__name__)
CORS(app)

# Minimum data points required
MIN_DATA_POINTS = 3

# ============================================
# SIMPLE LINEAR REGRESSION MODEL
# ============================================
class SimplePricePredictor:
    """Simple linear regression for price prediction"""
    
    def __init__(self):
        self.name = "LINEAR_REGRESSION"
        self.version = "1.0"
    
    def predict(self, historical_data, forecast_days=7):
        """
        Predict future prices using linear regression
        
        Args:
            historical_data: List of dicts with 'date' and 'price'
            forecast_days: Number of days to forecast
        
        Returns:
            predictions: List of predicted prices
            confidence: Model confidence score
            trend: Price trend direction
        """
        try:
            # Extract prices
            prices = [float(item['price']) for item in historical_data]
            
            if len(prices) < MIN_DATA_POINTS:
                raise ValueError(f"Need at least {MIN_DATA_POINTS} data points, got {len(prices)}")
            
            # Calculate trend using linear regression
            n = len(prices)
            x = np.arange(n)
            y = np.array(prices)
            
            # Calculate slope and intercept
            x_mean = np.mean(x)
            y_mean = np.mean(y)
            
            numerator = np.sum((x - x_mean) * (y - y_mean))
            denominator = np.sum((x - x_mean) ** 2)
            
            slope = numerator / denominator if denominator != 0 else 0
            intercept = y_mean - slope * x_mean
            
            # Generate predictions
            predictions = []
            variance = np.std(prices) if len(prices) > 1 else prices[-1] * 0.05
            
            for i in range(1, forecast_days + 1):
                future_x = n + i - 1
                predicted_price = slope * future_x + intercept
                
                # Add realistic variance
                noise = np.random.normal(0, variance * 0.1)
                final_price = max(0, predicted_price + noise)
                
                predictions.append({
                    'predictedPrice': round(final_price, 2),
                    'lowerBound': round(max(0, final_price - variance), 2),
                    'upperBound': round(final_price + variance, 2)
                })
            
            # Calculate confidence based on R-squared
            y_pred = slope * x + intercept
            ss_res = np.sum((y - y_pred) ** 2)
            ss_tot = np.sum((y - y_mean) ** 2)
            r_squared = 1 - (ss_res / ss_tot) if ss_tot != 0 else 0
            
            confidence = min(max(r_squared * 100, 50), 95)  # Between 50-95%
            
            # Determine trend
            trend = "UPWARD" if slope > 0.5 else "DOWNWARD" if slope < -0.5 else "STABLE"
            
            return predictions, round(confidence, 2), trend
            
        except Exception as e:
            logger.error(f"Prediction error: {str(e)}")
            raise

# Initialize predictor
predictor = SimplePricePredictor()

# ============================================
# API ENDPOINTS
# ============================================

@app.route('/health', methods=['GET'])
def health_check():
    """Health check endpoint"""
    return jsonify({
        'status': 'healthy',
        'model': predictor.name,
        'version': predictor.version,
        'minDataPoints': MIN_DATA_POINTS,
        'timestamp': datetime.now().isoformat()
    })

@app.route('/predict', methods=['POST'])
def predict_prices():
    """
    Predict crop prices
    
    Request body:
    {
        "cropName": "Wheat",
        "historicalPrices": [
            {"date": "2024-01-01", "price": 2100, "minPrice": 2050, "maxPrice": 2150},
            ...
        ],
        "forecastDays": 7
    }
    """
    try:
        data = request.get_json()
        
        # Validate input
        if not data:
            return jsonify({
                'success': False,
                'message': 'No data provided'
            }), 400
        
        if 'cropName' not in data or 'historicalPrices' not in data:
            return jsonify({
                'success': False,
                'message': 'Missing required fields: cropName, historicalPrices'
            }), 400
        
        crop_name = data['cropName']
        historical_data = data['historicalPrices']
        forecast_days = data.get('forecastDays', 7)
        
        logger.info(f"Predicting {forecast_days} days for {crop_name} with {len(historical_data)} data points")
        
        # Validate minimum data requirement
        if len(historical_data) < MIN_DATA_POINTS:
            logger.warning(f"Insufficient data: {len(historical_data)} points (minimum {MIN_DATA_POINTS} required)")
            return jsonify({
                'success': False,
                'message': f'Insufficient historical data. Need at least {MIN_DATA_POINTS} price records, got {len(historical_data)}. Please add more price history data.'
            }), 400
        
        # Make prediction
        predictions_data, confidence, trend = predictor.predict(
            historical_data, 
            forecast_days
        )
        
        # Format response with dates
        start_date = datetime.now() + timedelta(days=1)
        formatted_predictions = []
        
        for i, pred in enumerate(predictions_data):
            pred_date = start_date + timedelta(days=i)
            formatted_predictions.append({
                'date': pred_date.strftime('%Y-%m-%d'),
                'predictedPrice': pred['predictedPrice'],
                'lowerBound': pred['lowerBound'],
                'upperBound': pred['upperBound']
            })
        
        response = {
            'success': True,
            'message': f'Successfully generated {len(formatted_predictions)} predictions for {crop_name}',
            'predictions': formatted_predictions,
            'confidence': confidence,
            'trend': trend,
            'modelInfo': {
                'name': predictor.name,
                'version': predictor.version,
                'dataPoints': len(historical_data),
                'timestamp': datetime.now().isoformat()
            }
        }
        
        logger.info(f"Successfully generated {len(formatted_predictions)} predictions")
        
        return jsonify(response), 200
        
    except ValueError as ve:
        logger.error(f"Validation error: {str(ve)}")
        return jsonify({
            'success': False,
            'message': str(ve)
        }), 400
        
    except Exception as e:
        logger.error(f"Prediction failed: {str(e)}")
        return jsonify({
            'success': False,
            'message': f'Prediction failed: {str(e)}'
        }), 500

@app.route('/models', methods=['GET'])
def list_models():
    """List available prediction models"""
    return jsonify({
        'available_models': [
            {
                'name': 'LINEAR_REGRESSION',
                'description': 'Simple linear regression model',
                'version': '1.0',
                'active': True,
                'minDataPoints': MIN_DATA_POINTS
            }
        ]
    })

# ============================================
# ERROR HANDLERS
# ============================================

@app.errorhandler(404)
def not_found(error):
    return jsonify({
        'success': False,
        'message': 'Endpoint not found'
    }), 404

@app.errorhandler(500)
def internal_error(error):
    logger.error(f"Internal error: {str(error)}")
    return jsonify({
        'success': False,
        'message': 'Internal server error'
    }), 500

# ============================================
# MAIN
# ============================================

if __name__ == '__main__':
    logger.info("=" * 50)
    logger.info("Starting AI Price Prediction Service...")
    logger.info(f"Model: {predictor.name} v{predictor.version}")
    logger.info(f"Minimum data points required: {MIN_DATA_POINTS}")
    logger.info("=" * 50)
    
    # Run Flask app
    app.run(
        host='0.0.0.0',
        port=5000,
        debug=True
    )