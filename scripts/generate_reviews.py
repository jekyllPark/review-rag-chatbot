#!/usr/bin/env python3
"""
가라 리뷰 데이터 생성 스크립트

Usage:
    python scripts/generate_reviews.py --count 100000
    python scripts/generate_reviews.py --count 10000 --products 1000
"""

import argparse
import random
import mysql.connector
from datetime import datetime, timedelta
from faker import Faker

# Faker 한국어 설정
fake = Faker('ko_KR')

# 리뷰 템플릿 (카테고리별)
REVIEW_TEMPLATES = {
    'positive_short': [
        "정말 좋아요! 강력 추천합니다.",
        "품질이 훌륭해요. 만족합니다.",
        "배송도 빠르고 제품도 좋아요.",
        "가격 대비 정말 좋은 것 같아요.",
        "재구매 의사 100%입니다.",
        "기대 이상이에요. 만족합니다!",
        "품질 좋고 가성비 최고예요.",
        "정말 만족스러운 구매였습니다.",
    ],
    'positive_long': [
        "처음에는 반신반의했는데 생각보다 훨씬 좋네요. 배송도 빠르고 품질도 좋아서 만족합니다. 다음에도 재구매 할 의향이 있습니다.",
        "품질이 정말 좋습니다. 가격 대비 만족도가 높아요. 배송도 빠르게 왔고, 포장도 깔끔하게 되어 있었습니다. 강력 추천합니다!",
        "배송이 정말 빨라요! 주문한 다음날 바로 도착했습니다. 제품 품질도 기대 이상이고, 가격도 합리적이에요. 매우 만족스러운 구매였습니다.",
        "가성비가 정말 좋은 제품입니다. 다른 곳과 비교해봤는데 여기가 가장 저렴하고 품질도 좋았어요. 배송도 빠르고 포장도 튼튼해서 안전하게 받았습니다.",
        "재구매 의사 100%입니다. 품질도 좋고, 가격도 저렴하고, 배송도 빠르네요. 주변 사람들에게도 추천하고 있습니다. 다음에 또 구매할게요!",
    ],
    'neutral_short': [
        "보통이에요. 그냥 무난합니다.",
        "가격만큼은 하는 것 같아요.",
        "나쁘지 않아요. 쓸만합니다.",
        "평범한 제품입니다.",
        "그럭저럭 쓸만해요.",
    ],
    'neutral_long': [
        "기대했던 것보다는 조금 아쉽습니다. 품질은 나쁘지 않은데 가격을 생각하면 좀 더 좋았으면 좋겠어요. 그래도 쓸만은 합니다.",
        "보통이에요. 특별히 좋지도 나쁘지도 않은 평범한 제품입니다. 가격 대비로 보면 무난한 선택인 것 같아요.",
        "배송은 빨랐는데 제품 품질이 기대에 비해 조금 아쉬워요. 그래도 가격을 생각하면 쓸만한 것 같습니다.",
    ],
    'negative_short': [
        "별로예요. 실망했습니다.",
        "품질이 기대에 못 미쳐요.",
        "가격 대비 아쉬운 점이 많아요.",
        "다시는 안 살 것 같아요.",
        "기대했던 것과 너무 달라요.",
    ],
    'negative_long': [
        "품질이 기대에 많이 못 미칩니다. 사진과 실물이 달라서 실망스러워요. 배송은 빨랐지만 제품 자체가 아쉽습니다. 환불하고 싶네요.",
        "가격 대비 품질이 너무 떨어져요. 다른 곳에서 더 좋은 제품을 더 싼 가격에 봤는데 여기서 산 게 후회됩니다. 다시는 안 살 것 같아요.",
        "배송도 늦고 품질도 별로예요. 고객센터 응대도 불친절하고 전반적으로 만족스럽지 않은 구매였습니다. 별로 추천하고 싶지 않아요.",
    ],
}


def generate_review_text(rating):
    """평점에 따라 리뷰 텍스트 생성"""
    if rating >= 4:
        # 긍정 리뷰 (70% 짧은, 30% 긴)
        category = 'positive_short' if random.random() < 0.7 else 'positive_long'
    elif rating == 3:
        # 중립 리뷰 (60% 짧은, 40% 긴)
        category = 'neutral_short' if random.random() < 0.6 else 'neutral_long'
    else:
        # 부정 리뷰 (50% 짧은, 50% 긴)
        category = 'negative_short' if random.random() < 0.5 else 'negative_long'

    return random.choice(REVIEW_TEMPLATES[category])


def generate_rating():
    """평점 분포에 따라 평점 생성 (4-5: 65%, 3: 25%, 1-2: 10%)"""
    rand = random.random()
    if rand < 0.65:
        return random.choice([4, 5])
    elif rand < 0.90:
        return 3
    else:
        return random.choice([1, 2])


def generate_reviews(count, num_products=5000):
    """리뷰 데이터 생성"""
    reviews = []

    # 상품 ID 리스트 생성
    product_ids = [f"product-{i:06d}" for i in range(1, num_products + 1)]

    # 각 상품당 평균 리뷰 수 계산
    reviews_per_product = count // num_products

    print(f"총 {count:,}개의 리뷰를 {num_products:,}개 상품에 생성합니다.")
    print(f"상품당 평균 리뷰 수: {reviews_per_product}")

    review_id = 1
    for i in range(count):
        # 상품 ID 선택 (일부 인기 상품에 더 많은 리뷰)
        if random.random() < 0.3:
            # 30% 확률로 인기 상품 (상위 20%)
            product_id = random.choice(product_ids[:int(num_products * 0.2)])
        else:
            # 70% 확률로 일반 분포
            product_id = random.choice(product_ids)

        rating = generate_rating()
        review_text = generate_review_text(rating)

        # 랜덤 날짜 생성 (최근 1년 이내)
        days_ago = random.randint(0, 365)
        created_at = datetime.now() - timedelta(days=days_ago)

        review = {
            'review_id': f"review-{review_id:08d}",
            'product_id': product_id,
            'user_id': f"user-{random.randint(1, count // 2):08d}",
            'rating': rating,
            'review_text': review_text,
            'created_at': created_at,
        }

        reviews.append(review)
        review_id += 1

        if (i + 1) % 10000 == 0:
            print(f"진행 중... {i + 1:,} / {count:,}")

    return reviews


def insert_to_mysql(reviews, host='localhost', port=3306, user='rag_user', password='ragpassword', database='rag_db'):
    """MySQL에 데이터 삽입"""
    print(f"\nMySQL 연결 중... (host={host}, port={port}, database={database})")

    conn = mysql.connector.connect(
        host=host,
        port=port,
        user=user,
        password=password,
        database=database
    )

    cursor = conn.cursor()

    # 배치 삽입
    batch_size = 1000
    total_inserted = 0

    for i in range(0, len(reviews), batch_size):
        batch = reviews[i:i + batch_size]

        sql = """
        INSERT INTO reviews (review_id, product_id, user_id, rating, review_text, created_at, embedding_status)
        VALUES (%s, %s, %s, %s, %s, %s, 'pending')
        """

        values = [
            (r['review_id'], r['product_id'], r['user_id'], r['rating'], r['review_text'], r['created_at'])
            for r in batch
        ]

        cursor.executemany(sql, values)
        conn.commit()

        total_inserted += len(batch)
        if total_inserted % 10000 == 0:
            print(f"삽입 완료: {total_inserted:,} / {len(reviews):,}")

    cursor.close()
    conn.close()

    print(f"\n총 {total_inserted:,}개의 리뷰가 MySQL에 저장되었습니다.")


def main():
    parser = argparse.ArgumentParser(description='가라 리뷰 데이터 생성')
    parser.add_argument('--count', type=int, default=100000, help='생성할 리뷰 수 (기본값: 100000)')
    parser.add_argument('--products', type=int, default=5000, help='상품 수 (기본값: 5000)')
    parser.add_argument('--host', type=str, default='localhost', help='MySQL 호스트 (기본값: localhost)')
    parser.add_argument('--port', type=int, default=3306, help='MySQL 포트 (기본값: 3306)')
    parser.add_argument('--user', type=str, default='rag_user', help='MySQL 사용자 (기본값: rag_user)')
    parser.add_argument('--password', type=str, default='ragpassword', help='MySQL 비밀번호 (기본값: ragpassword)')
    parser.add_argument('--database', type=str, default='rag_db', help='MySQL 데이터베이스 (기본값: rag_db)')

    args = parser.parse_args()

    print("=" * 60)
    print("가라 리뷰 데이터 생성기")
    print("=" * 60)

    # 리뷰 데이터 생성
    reviews = generate_reviews(args.count, args.products)

    # MySQL에 삽입
    insert_to_mysql(
        reviews,
        host=args.host,
        port=args.port,
        user=args.user,
        password=args.password,
        database=args.database
    )

    print("\n" + "=" * 60)
    print("완료!")
    print("=" * 60)
    print(f"\n다음 명령으로 임베딩 배치를 실행하세요:")
    print(f"  ./gradlew embedding-batch:bootRun")


if __name__ == '__main__':
    main()
